package com.fullsekurity.globe

/**
 * Creat a point in 3D space.
 */
data class MSPoint(val x: Float, val y: Float, val z: Float)

/**
 * Create a column by row matrix (column is always 4 and row is always 4) with all entries = 0.0f.
 */
data class MSMatrix(var column: Int, var row: Int) {
    var matrix = arrayOf(arrayOf(0.0f, 0.0f, 0.0f, 0.0f), arrayOf(0.0f, 0.0f, 0.0f, 0.0f), arrayOf(0.0f, 0.0f, 0.0f, 0.0f), arrayOf(0.0f, 0.0f, 0.0f, 0.0f))
}

/**
 * Handle 3D transformations for globe view rotations.
 */
class Globe3DTransform {

    /**
     * Create a column by row matrix (column is always 4 and row is always 4) with all entries = 0.0f.
     */
    private fun dbMatrixMake(column: Int, row: Int): MSMatrix {
        return MSMatrix(column, row)
    }

    /**
     * Create a column by row matrix (column is always 4 and row is always 4) from a given array of column*row (16) elements.
     */
    private fun dbMatrixMakeFromArray(column: Int, row: Int, data: FloatArray): MSMatrix {
        val dbMatrix = MSMatrix(column, row)
        for (i in 0 until column) {
            for (j in 0 until row) {
                dbMatrix.matrix[i][j] = data[i*row + j]
            }
        }
        return dbMatrix
    }
/*
    /**
     * Not used, except might be needed for future debugging.
     */
    private fun dumpMatrix(a: MSMatrix) {
        for (i in 0 until 4) {
            Log.d("GESTURE", String.format("MATRIX %d: %10f.2  %10f.2  %10f.2  %10f.2", i, a.matrix[i][0], a.matrix[i][1], a.matrix[i][2], a.matrix[i][3]))
        }
    }
*/
    /**
     * Multiply two matrices a and b to return a resultant product matrix
     */
    private fun dbMatrixMultiply(a: MSMatrix, b: MSMatrix): MSMatrix {
        val result = dbMatrixMake(a.column, b.row)
        for (i in 0 until a.column) {
            for (j in 0 until b.row) {
                for (k in 0 until a.row) {
                    result.matrix[i][j] += a.matrix[i][k] * b.matrix[k][j]
                }
            }
        }
        return result
    }

    /**
     * Rotate a point in 3D space.
     * I am not real sure what the direction and angle parameters do. It is very complicated, and will likely require a good matrix mathmetician to explain it.
     */
    fun msPointMakeRotation(point: MSPoint, direction: MSPoint, angle: Float): MSPoint {
        if (angle == 0.0f) {
            return point
        }
        val temp2: FloatArray =  floatArrayOf(point.x, point.y, point.z, 1.0f)
        var result = dbMatrixMakeFromArray(1, 4, temp2)

        if (direction.z * direction.z + direction.y * direction.y != 0.0f) {
            val t = direction.z * direction.z + direction.y * direction.y
            val cos1 = (direction.z / kotlin.math.sqrt(t.toDouble())).toFloat()
            val sin1 = (direction.y / kotlin.math.sqrt(t.toDouble())).toFloat()
            val t1 = floatArrayOf(
                1.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                cos1,
                sin1,
                0.0f,
                0.0f,
                -sin1,
                cos1,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                1.0f
            )
            val m1 = dbMatrixMakeFromArray(4, 4, t1)
            result = dbMatrixMultiply(result, m1)
        }

        if (direction.x * direction.x + direction.y * direction.y + direction.z * direction.z != 0.0f) {
            val t2 = direction.z * direction.z + direction.y * direction.y
            val t3 = direction.z * direction.z + direction.y * direction.y + direction.x * direction.x
            val cos2 = (kotlin.math.sqrt(t2.toDouble()) / kotlin.math.sqrt(t3.toDouble())).toFloat()
            val sin2 = (-direction.x / kotlin.math.sqrt(t3.toDouble())).toFloat()
            val t1 = floatArrayOf(
                cos2,
                0.0f,
                -sin2,
                0.0f,
                0.0f,
                1.0f,
                0.0f,
                0.0f,
                sin2,
                0.0f,
                cos2,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                1.0f
            )
            val m2 = dbMatrixMakeFromArray(4, 4, t1)
            result = dbMatrixMultiply(result, m2)
        }
        
        val cos3 = kotlin.math.cos(angle.toDouble()).toFloat()
        val sin3 = kotlin.math.sin(angle.toDouble()).toFloat()
        val t0 = floatArrayOf(
            cos3,
            sin3,
            0.0f,
            0.0f,
            -sin3,
            cos3,
            0.0f,
            0.0f,
            0.0f,
            0.0f,
            1.0f,
            0.0f,
            0.0f,
            0.0f,
            0.0f,
            1.0f
        )
        val m3 = dbMatrixMakeFromArray(4, 4, t0)
        result = dbMatrixMultiply(result, m3)

        if (direction.x * direction.x + direction.y * direction.y + direction.z * direction.z != 0.0f) {
            val t2 = direction.z * direction.z + direction.y * direction.y
            val t3 = direction.z * direction.z + direction.y * direction.y + direction.x * direction.x
            val cos2 = (kotlin.math.sqrt(t2.toDouble()) / kotlin.math.sqrt(t3.toDouble())).toFloat()
            val sin2 = (-direction.x / kotlin.math.sqrt(t3.toDouble())).toFloat()
            val t1 = floatArrayOf(
                cos2,
                0.0f,
                sin2,
                0.0f,
                0.0f,
                1.0f,
                0.0f,
                0.0f,
                -sin2,
                0.0f,
                cos2,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                1.0f
            )
            val m5 = dbMatrixMakeFromArray(4, 4, t1)
            result = dbMatrixMultiply(result, m5)
        }

        if (direction.z * direction.z + direction.y * direction.y != 0.0f) {
            val t2 = direction.z * direction.z + direction.y * direction.y
            val cos4 = (direction.z / kotlin.math.sqrt(t2.toDouble())).toFloat()
            val sin4 = (direction.y / kotlin.math.sqrt(t2.toDouble())).toFloat()
            val t1 = floatArrayOf(
                1.0f,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                cos4,
                -sin4,
                0.0f,
                0.0f,
                sin4,
                cos4,
                0.0f,
                0.0f,
                0.0f,
                0.0f,
                1.0f
            )
            val m4 = dbMatrixMakeFromArray(4, 4, t1)
            result = dbMatrixMultiply(result, m4)
        }

        return MSPoint(
            result.matrix[0][0],
            result.matrix[0][1],
            result.matrix[0][2]
        )
    }

}