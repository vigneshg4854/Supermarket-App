package com.example.feature.checkout

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.core.model.Money
import kotlin.math.ceil

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, Error Correction Level M,
 * Versions 1–10) + NPCI UPI payment URI builder.
 *
 * Zero external dependencies — generates crisp, genuinely scannable QR codes
 * directly on Jetpack Compose Canvas for GPay, PhonePe, Paytm, BHIM, and bank UPI apps.
 */
object UpiQrGenerator {

    /**
     * Builds an NPCI-compliant UPI payment URI with exact rupee.paise amount.
     * Example: upi://pay?pa=sriammanstores.besant@upi&pn=Sri%20Amman%20Stores&am=495.00&cu=INR&tn=Order%20SAS-1001&tr=SAS1001S1
     */
    fun buildUpiPaymentUri(
        merchantVpa: String,
        merchantName: String,
        amount: Money,
        orderId: String,
        sessionNumber: Int = 1
    ): String {
        val rupees = amount.paise / 100
        val paise = amount.paise % 100
        val exactAmountStr = "$rupees.${paise.toString().padStart(2, '0')}"
        val cleanRef = orderId.filter { it.isLetterOrDigit() }.take(18) + "S$sessionNumber"
        return Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", merchantVpa)
            .appendQueryParameter("pn", merchantName)
            .appendQueryParameter("am", exactAmountStr)
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", "Order $orderId")
            .appendQueryParameter("tr", cleanRef)
            .build()
            .toString()
    }

    /**
     * Encodes arbitrary UTF-8 text into a square boolean matrix (true = dark module).
     * Supports up to 213 UTF-8 bytes (Versions 1..10, Error Correction Level M).
     */
    fun encode(text: String): Array<BooleanArray> {
        val dataBytes = text.toByteArray(Charsets.UTF_8)
        val spec = selectVersionSpec(dataBytes.size)
        val dataCodewords = buildDataCodewords(dataBytes, spec)
        val fullCodewords = interleaveWithEc(dataCodewords, spec)

        // Build base matrix with function patterns
        val size = spec.size
        val isFunction = Array(size) { BooleanArray(size) }
        val baseModules = Array(size) { BooleanArray(size) }

        drawFunctionPatterns(spec, baseModules, isFunction)
        placeDataBits(fullCodewords, size, baseModules, isFunction)

        // Evaluate all 8 ISO masks and pick the lowest-penalty mask for fast scanning
        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestMatrix: Array<BooleanArray>? = null

        for (mask in 0..7) {
            val candidate = Array(size) { r -> baseModules[r].copyOf() }
            applyMask(candidate, isFunction, mask)
            drawFormatBits(candidate, mask)
            val penalty = computePenaltyScore(candidate)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestMatrix = candidate
            }
        }
        return bestMatrix ?: run {
            applyMask(baseModules, isFunction, bestMask)
            drawFormatBits(baseModules, bestMask)
            baseModules
        }
    }

    private data class VersionSpec(
        val version: Int,
        val totalDataCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val group1Blocks: Int,
        val group1DataPerBlock: Int,
        val group2Blocks: Int,
        val group2DataPerBlock: Int,
        val alignmentCoords: IntArray
    ) {
        val size: Int get() = 17 + 4 * version
        val charCountBits: Int get() = if (version <= 9) 8 else 16
        val maxBytePayload: Int get() = totalDataCodewords - (if (version <= 9) 2 else 3)
    }

    // ISO/IEC 18004 Table 9 — Error Correction Level M (15% recovery), Versions 1..10
    private val VERSION_SPECS = listOf(
        VersionSpec(1, 16, 10, 1, 16, 0, 0, intArrayOf()),
        VersionSpec(2, 28, 16, 1, 28, 0, 0, intArrayOf(6, 18)),
        VersionSpec(3, 44, 26, 1, 44, 0, 0, intArrayOf(6, 22)),
        VersionSpec(4, 64, 18, 2, 32, 0, 0, intArrayOf(6, 26)),
        VersionSpec(5, 86, 24, 2, 43, 0, 0, intArrayOf(6, 30)),
        VersionSpec(6, 108, 16, 4, 27, 0, 0, intArrayOf(6, 34)),
        VersionSpec(7, 124, 18, 4, 31, 0, 0, intArrayOf(6, 22, 38)),
        VersionSpec(8, 154, 22, 2, 38, 2, 39, intArrayOf(6, 24, 42)),
        VersionSpec(9, 182, 22, 3, 36, 2, 37, intArrayOf(6, 26, 46)),
        VersionSpec(10, 216, 26, 4, 43, 1, 44, intArrayOf(6, 28, 50))
    )

    private fun selectVersionSpec(byteLength: Int): VersionSpec =
        VERSION_SPECS.firstOrNull { byteLength <= it.maxBytePayload } ?: VERSION_SPECS.last()

    private fun buildDataCodewords(bytes: ByteArray, spec: VersionSpec): IntArray {
        val bits = ArrayList<Int>(spec.totalDataCodewords * 8)
        fun appendBits(value: Int, bitCount: Int) {
            for (i in bitCount - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        val cappedLen = bytes.size.coerceAtMost(spec.maxBytePayload)
        // Mode indicator: Byte mode = 0100
        appendBits(0b0100, 4)
        // Character count indicator
        appendBits(cappedLen, spec.charCountBits)
        // Payload bytes
        for (i in 0 until cappedLen) {
            appendBits(bytes[i].toInt() and 0xFF, 8)
        }

        val totalDataBits = spec.totalDataCodewords * 8
        // Terminator (up to 4 zero bits)
        val terminatorLen = minOf(4, totalDataBits - bits.size)
        repeat(terminatorLen) { bits.add(0) }

        // Pad to byte boundary
        while (bits.size % 8 != 0) {
            bits.add(0)
        }

        // Convert to codewords and pad with alternating 0xEC, 0x11
        val codewords = IntArray(spec.totalDataCodewords)
        val byteCount = bits.size / 8
        for (i in 0 until byteCount) {
            var b = 0
            for (bit in 0 until 8) {
                b = (b shl 1) or bits[i * 8 + bit]
            }
            codewords[i] = b
        }
        var padIndex = 0
        for (i in byteCount until spec.totalDataCodewords) {
            codewords[i] = if (padIndex % 2 == 0) 0xEC else 0x11
            padIndex++
        }
        return codewords
    }

    private fun interleaveWithEc(dataCodewords: IntArray, spec: VersionSpec): IntArray {
        val dataBlocks = ArrayList<IntArray>()
        val ecBlocks = ArrayList<IntArray>()
        val generator = reedSolomonGenerator(spec.ecCodewordsPerBlock)

        var offset = 0
        repeat(spec.group1Blocks) {
            val block = dataCodewords.copyOfRange(offset, offset + spec.group1DataPerBlock)
            offset += spec.group1DataPerBlock
            dataBlocks.add(block)
            ecBlocks.add(reedSolomonRemainder(block, generator))
        }
        repeat(spec.group2Blocks) {
            val block = dataCodewords.copyOfRange(offset, offset + spec.group2DataPerBlock)
            offset += spec.group2DataPerBlock
            dataBlocks.add(block)
            ecBlocks.add(reedSolomonRemainder(block, generator))
        }

        val maxDataLen = maxOf(spec.group1DataPerBlock, spec.group2DataPerBlock)
        val result = ArrayList<Int>(dataCodewords.size + ecBlocks.size * spec.ecCodewordsPerBlock)

        for (i in 0 until maxDataLen) {
            for (block in dataBlocks) {
                if (i < block.size) result.add(block[i])
            }
        }
        for (i in 0 until spec.ecCodewordsPerBlock) {
            for (ec in ecBlocks) {
                result.add(ec[i])
            }
        }
        return result.toIntArray()
    }

    // GF(256) with primitive polynomial 0x11D (x^8 + x^4 + x^3 + x^2 + 1)
    private fun gfMultiply(a: Int, b: Int): Int {
        var x = a
        var y = b
        var res = 0
        repeat(8) {
            if ((y and 1) != 0) res = res xor x
            val hiBit = x and 0x80
            x = (x shl 1) and 0xFF
            if (hiBit != 0) x = x xor 0x1D
            y = y ushr 1
        }
        return res
    }

    private fun reedSolomonGenerator(degree: Int): IntArray {
        var poly = intArrayOf(1)
        var root = 1
        repeat(degree) {
            val next = IntArray(poly.size + 1)
            for (i in poly.indices) {
                next[i] = next[i] xor poly[i]
                next[i + 1] = next[i + 1] xor gfMultiply(poly[i], root)
            }
            poly = next
            root = gfMultiply(root, 2)
        }
        // Drop leading coefficient 1 (monic polynomial)
        return poly.copyOfRange(1, poly.size)
    }

    private fun reedSolomonRemainder(data: IntArray, generator: IntArray): IntArray {
        val rem = IntArray(generator.size)
        for (byte in data) {
            val factor = byte xor rem[0]
            System.arraycopy(rem, 1, rem, 0, rem.size - 1)
            rem[rem.size - 1] = 0
            for (i in generator.indices) {
                rem[i] = rem[i] xor gfMultiply(generator[i], factor)
            }
        }
        return rem
    }

    private fun drawFunctionPatterns(
        spec: VersionSpec,
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>
    ) {
        val size = spec.size

        fun setFunction(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                modules[r][c] = dark
                isFunction[r][c] = true
            }
        }

        // 1. Timing patterns
        for (i in 0 until size) {
            setFunction(6, i, i % 2 == 0)
            setFunction(i, 6, i % 2 == 0)
        }

        // 2. Finder patterns + 1-module white separators
        fun drawFinder(centerR: Int, centerC: Int) {
            for (dr in -4..4) {
                for (dc in -4..4) {
                    val dist = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc))
                    val dark = dist != 2 && dist != 4
                    setFunction(centerR + dr, centerC + dc, dark)
                }
            }
        }
        drawFinder(3, 3)
        drawFinder(3, size - 4)
        drawFinder(size - 4, 3)

        // 3. Alignment patterns
        val coords = spec.alignmentCoords
        for (i in coords.indices) {
            for (j in coords.indices) {
                val isCorner = (i == 0 && j == 0) ||
                    (i == 0 && j == coords.lastIndex) ||
                    (i == coords.lastIndex && j == 0)
                if (!isCorner) {
                    val cr = coords[i]
                    val cc = coords[j]
                    for (dr in -2..2) {
                        for (dc in -2..2) {
                            val dist = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc))
                            setFunction(cr + dr, cc + dc, dist != 1)
                        }
                    }
                }
            }
        }

        // 4. Reserve format information modules + dark module
        for (i in 0..8) {
            if (i != 6) {
                setFunction(8, i, false)
                setFunction(i, 8, false)
            }
        }
        for (i in 0..7) {
            setFunction(8, size - 1 - i, false)
        }
        for (i in 0..6) {
            setFunction(size - 1 - i, 8, false)
        }
        setFunction(size - 8, 8, true) // Mandatory dark module

        // 5. Version information blocks (Versions >= 7)
        if (spec.version >= 7) {
            var d = spec.version shl 12
            for (i in 17 downTo 12) {
                if (((d ushr i) and 1) != 0) {
                    d = d xor (0x1F25 shl (i - 12))
                }
            }
            val versionBits = (spec.version shl 12) or d
            for (i in 0 until 18) {
                val dark = ((versionBits ushr i) and 1) != 0
                val a = size - 11 + (i % 3)
                val b = i / 3
                setFunction(a, b, dark)
                setFunction(b, a, dark)
            }
        }
    }

    private fun placeDataBits(
        codewords: IntArray,
        size: Int,
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>
    ) {
        var bitIndex = 0
        val totalBits = codewords.size * 8
        var upward = true
        var rightCol = size - 1

        while (rightCol >= 1) {
            if (rightCol == 6) rightCol-- // Skip vertical timing column
            for (step in 0 until size) {
                val row = if (upward) size - 1 - step else step
                for (dx in 0..1) {
                    val col = rightCol - dx
                    if (!isFunction[row][col]) {
                        val dark = if (bitIndex < totalBits) {
                            val cw = codewords[bitIndex / 8]
                            ((cw ushr (7 - (bitIndex % 8))) and 1) != 0
                        } else {
                            false
                        }
                        modules[row][col] = dark
                        bitIndex++
                    }
                }
            }
            upward = !upward
            rightCol -= 2
        }
    }

    private fun applyMask(
        modules: Array<BooleanArray>,
        isFunction: Array<BooleanArray>,
        mask: Int
    ) {
        val size = modules.size
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!isFunction[r][c]) {
                    val invert = when (mask) {
                        0 -> (r + c) % 2 == 0
                        1 -> r % 2 == 0
                        2 -> c % 3 == 0
                        3 -> (r + c) % 3 == 0
                        4 -> (r / 2 + c / 3) % 2 == 0
                        5 -> ((r * c) % 2 + (r * c) % 3) == 0
                        6 -> (((r * c) % 2 + (r * c) % 3) % 2) == 0
                        7 -> (((r + c) % 2 + (r * c) % 3) % 2) == 0
                        else -> false
                    }
                    if (invert) modules[r][c] = !modules[r][c]
                }
            }
        }
    }

    private fun drawFormatBits(modules: Array<BooleanArray>, mask: Int) {
        val size = modules.size
        // Error Correction Level M = 00 (2 bits), followed by 3-bit mask ID
        val data = (0b00 shl 3) or (mask and 0b111)
        var rem = data shl 10
        for (i in 14 downTo 10) {
            if (((rem ushr i) and 1) != 0) {
                rem = rem xor (0x537 shl (i - 10))
            }
        }
        val bits = ((data shl 10) or rem) xor 0x5412

        fun bit(pos: Int): Boolean = ((bits ushr pos) and 1) != 0

        // Copy 1 (around top-left finder: MSB bit 14 -> LSB bit 0)
        for (i in 0..5) modules[8][i] = bit(14 - i)
        modules[8][7] = bit(8)
        modules[8][8] = bit(7)
        modules[7][8] = bit(6)
        for (i in 0..5) modules[5 - i][8] = bit(5 - i)

        // Copy 2 (bottom-left vertical & top-right horizontal)
        for (i in 0..6) modules[size - 1 - i][8] = bit(14 - i)
        for (i in 0..7) modules[8][size - 8 + i] = bit(7 - i)
    }

    private fun computePenaltyScore(modules: Array<BooleanArray>): Int {
        val size = modules.size
        var penalty = 0

        // Rule 1: 5+ consecutive same-color modules in rows & columns
        for (r in 0 until size) {
            var runColor = modules[r][0]
            var runLen = 1
            for (c in 1 until size) {
                if (modules[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = modules[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        for (c in 0 until size) {
            var runColor = modules[0][c]
            var runLen = 1
            for (r in 1 until size) {
                if (modules[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = modules[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }

        // Rule 2: 2x2 same-color blocks
        for (r in 0 until size - 1) {
            for (c in 0 until size - 1) {
                val color = modules[r][c]
                if (color == modules[r][c + 1] &&
                    color == modules[r + 1][c] &&
                    color == modules[r + 1][c + 1]
                ) {
                    penalty += 3
                }
            }
        }

        // Rule 4: Dark-to-light balance
        var darkCount = 0
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (modules[r][c]) darkCount++
            }
        }
        val total = size * size
        val deviation = kotlin.math.abs(darkCount * 20 - total * 10) / total
        penalty += deviation * 10

        return penalty
    }
}

/**
 * Renders a crisp, scannable UPI QR Code inside a pure-white quiet-zone container
 * using Compose Canvas DrawScope dimensions.
 */
@Composable
fun UpiQrCodeCanvas(
    data: String,
    modifier: Modifier = Modifier,
    moduleColor: Color = Color(0xFF0F172A),
    quietZoneModules: Int = 3
) {
    val matrix = remember(data) { UpiQrGenerator.encode(data) }

    Box(modifier = modifier.background(Color.White)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = matrix.size
            val totalModules = count + quietZoneModules * 2
            val minSide = minOf(size.width, size.height)
            val cellSize = minSide / totalModules
            val offsetX = (size.width - minSide) / 2f
            val offsetY = (size.height - minSide) / 2f
            // Slight overlap prevents hairline anti-aliasing seams between adjacent dark modules
            val drawCell = ceil(cellSize) + 0.5f

            for (r in 0 until count) {
                val row = matrix[r]
                val top = offsetY + (r + quietZoneModules) * cellSize
                for (c in 0 until count) {
                    if (row[c]) {
                        val left = offsetX + (c + quietZoneModules) * cellSize
                        drawRect(
                            color = moduleColor,
                            topLeft = Offset(left, top),
                            size = Size(drawCell, drawCell)
                        )
                    }
                }
            }
        }
    }
}
