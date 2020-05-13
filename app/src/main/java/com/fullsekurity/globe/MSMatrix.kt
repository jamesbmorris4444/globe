package com.fullsekurity.globe

import java.lang.Math.sqrt

data class DBMatrix(var column: Int, var row: Int) {
    lateinit var matrix: Array<Array<Float>>
}
// struct DBMatrix {
//    NSInteger column;
//    NSInteger row;
//    CGFloat matrix[4][4];
//};

class MSMatrix {
    lateinit var dbMatrix: DBMatrix

    fun DBMatrixMake(column: Int, row: Int): DBMatrix {
        dbMatrix = DBMatrix(column, row)
        for (i in 0 until column) {
            for (j in 0 until row) {
                dbMatrix.matrix[i][j] = 0.0f
            }
        }
        return dbMatrix
    }
//  static DBMatrix DBMatrixMake(NSInteger column, NSInteger row) {
//      DBMatrix matrix;
//      matrix.column = column;
//      matrix.row = row;
//      for(NSInteger i = 0; i < column; i++){
//          for(NSInteger j = 0; j < row; j++){
//              matrix.matrix[i][j] = 0;
//          }
//      }
//      
//      return matrix;
//  }

    fun DBMatrixMakeFromArray(column: Int, row: Int, data: Array<Float>): DBMatrix {
        dbMatrix = DBMatrixMake(column, row)
        for (i in 0 until column) {
            for (j in 0 until row) {
                dbMatrix.matrix[i][j] = data[i*row + j]
            }
        }
        return dbMatrix
    }
//  static DBMatrix DBMatrixMakeFromArray(NSInteger column, NSInteger row, CGFloat *data) {
//      DBMatrix matrix = DBMatrixMake(column, row);
//      for (int i = 0; i < column; i ++) {
//          CGFloat *t = data + (i * row);
//          for (int j = 0; j < row; j++) {
//              matrix.matrix[i][j] = *(t + j);
//          }
//      }
//      return matrix;
//  }

    fun DBMatrixMutiply(a: DBMatrix, b: DBMatrix): DBMatrix {
        var result = DBMatrixMake(a.column, b.row)
        for (i in 0 until a.column) {
            for (j in 0 until b.row) {
                for (k in 0 until a.row) {
                    result.matrix[i][j] = result.matrix[i][j] + (a.matrix[i][k] * b.matrix[k][j])
                }
            }
        }
        return dbMatrix
    } 
//  static DBMatrix DBMatrixMutiply(DBMatrix a, DBMatrix b) {
//      DBMatrix result = DBMatrixMake(a.column, b.row);
//      for(NSInteger i = 0; i < a.column; i ++){
//          for(NSInteger j = 0; j < b.row; j ++){
//              for(NSInteger k = 0; k < a.row; k++){
//                  result.matrix[i][j] += a.matrix[i][k] * b.matrix[k][j];
//              }
//          }
//      }
//      return result;
//  }

    fun MSPointMakeRotation(point: MSPoint, direction: MSPoint, angle: Float): MSPoint {
        if (angle == 0.0f) {
            return point
        }
        val temp2 =  floatArrayOf(point.x, point.y, point.z, 1.0f) as Array<Float>
        var result = DBMatrixMakeFromArray(1, 4, temp2)
////    CGFloat temp1[4] = {direction.x, direction.y, direction.z, 1};
////    DBMatrix directionM = DBMatrixMakeFromArray(1, 4, temp1);
//      if (angle == 0) {
//          return point;
//      }
//
//      CGFloat temp2[1][4] = {point.x, point.y, point.z, 1};
////    DBMatrix pointM = DBMatrixMakeFromArray(1, 4, *temp2);
//      DBMatrix result = DBMatrixMakeFromArray(1, 4, *temp2);

        if (direction.z * direction.z + direction.y * direction.y != 0.0f) {
            val t = direction.z * direction.z + direction.y * direction.y
            var cos1 = (direction.z / kotlin.math.sqrt(t.toDouble())).toFloat()
            var sin1 = (direction.y / kotlin.math.sqrt(t.toDouble())).toFloat()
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
            ) as Array<Float>
            val m1 = DBMatrixMakeFromArray(4, 4, t1)
            result = DBMatrixMutiply(result, m1)
        }
//      if (direction.z * direction.z + direction.y * direction.y != 0) {
//          CGFloat cos1 = direction.z / sqrt(direction.z * direction.z + direction.y * direction.y);
//          CGFloat sin1 = direction.y / sqrt(direction.z * direction.z + direction.y * direction.y);
//          CGFloat t1[4][4] = {{1, 0, 0, 0}, {0, cos1, sin1, 0}, {0, -sin1, cos1, 0}, {0, 0, 0, 1}};
//          DBMatrix m1 = DBMatrixMakeFromArray(4, 4, *t1);
//          result = DBMatrixMutiply(result, m1);
//      }

        if (direction.x * direction.x + direction.y * direction.y != 0.0f) {
            val t2 = direction.z * direction.z + direction.y * direction.y
            val t3 = direction.z * direction.z + direction.y * direction.y+ direction.x * direction.x
            var cos2 = (kotlin.math.sqrt(t2.toDouble()) / kotlin.math.sqrt(t3.toDouble())).toFloat()
            var sin2 = (-direction.x / kotlin.math.sqrt(t3.toDouble())).toFloat()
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
            ) as Array<Float>
            val m2 = DBMatrixMakeFromArray(4, 4, t1)
            result = DBMatrixMutiply(result, m2)
        }
//      if (direction.x * direction.x + direction.y * direction.y + direction.z * direction.z != 0) {
//          CGFloat cos2 = sqrt(direction.y * direction.y + direction.z * direction.z) / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//          CGFloat sin2 = -direction.x / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//          CGFloat t2[4][4] = {{cos2, 0, -sin2, 0}, {0, 1, 0, 0}, {sin2, 0, cos2, 0}, {0, 0, 0, 1}};
//          DBMatrix m2 = DBMatrixMakeFromArray(4, 4, *t2);
//          result = DBMatrixMutiply(result, m2);
//      }
        
        var cos3 = kotlin.math.cos(angle.toDouble()).toFloat()
        var sin3 = kotlin.math.sin(angle.toDouble()).toFloat()
        val t1 = floatArrayOf(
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
        ) as Array<Float>
        val m3 = DBMatrixMakeFromArray(4, 4, t1)
        result = DBMatrixMutiply(result, m3)
//      CGFloat cos3 = cos(angle);
//      CGFloat sin3 = sin(angle);
//      CGFloat t3[4][4] = {{cos3, sin3, 0, 0}, {-sin3, cos3, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}};
//      DBMatrix m3 = DBMatrixMakeFromArray(4, 4, *t3);
//      result = DBMatrixMutiply(result, m3);

        if (direction.x * direction.y + direction.y * direction.y + direction.y * direction.y != 0.0f) {
            val t2 = direction.z * direction.z + direction.y * direction.y
            val t3 =
                direction.z * direction.z + direction.y * direction.y + direction.x * direction.x
            var cos2 = (kotlin.math.sqrt(t2.toDouble()) / kotlin.math.sqrt(t3.toDouble())).toFloat()
            var sin2 = (-direction.x / kotlin.math.sqrt(t3.toDouble())).toFloat()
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
            ) as Array<Float>
            val m3 = DBMatrixMakeFromArray(4, 4, t1)
            result = DBMatrixMutiply(result, m3)
        }
//      if (direction.x * direction.x + direction.y * direction.y + direction.z * direction.z != 0) {
//          CGFloat cos2 = sqrt(direction.y * direction.y + direction.z * direction.z) / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//          CGFloat sin2 = -direction.x / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//          CGFloat t2_[4][4] = {{cos2, 0, sin2, 0}, {0, 1, 0, 0}, {-sin2, 0, cos2, 0}, {0, 0, 0, 1}};
//          DBMatrix m2_ = DBMatrixMakeFromArray(4, 4, *t2_);
//          result = DBMatrixMutiply(result, m2_);
//      }

        if (direction.x * direction.y + direction.y * direction.y + direction.y * direction.y != 0.0f) {
            val t2 = direction.z * direction.z + direction.y * direction.y
            var cos4 = (direction.z / kotlin.math.sqrt(t2.toDouble())).toFloat()
            var sin4 = (direction.x / kotlin.math.sqrt(t2.toDouble())).toFloat()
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
            ) as Array<Float>
            val m4 = DBMatrixMakeFromArray(4, 4, t1)
            result = DBMatrixMutiply(result, m4)
        }
//      if (direction.z * direction.z + direction.y * direction.y != 0) {
//          CGFloat cos1 = direction.z / sqrt(direction.z * direction.z + direction.y * direction.y);
//          CGFloat sin1 = direction.y / sqrt(direction.z * direction.z + direction.y * direction.y);
//          CGFloat t1_[4][4] = {{1, 0, 0, 0}, {0, cos1, -sin1, 0}, {0, sin1, cos1, 0}, {0, 0, 0, 1}};
//          DBMatrix m1_ = DBMatrixMakeFromArray(4, 4, *t1_);
//          result = DBMatrixMutiply(result, m1_);
//      }


        return MSPoint(result.matrix[0][0], result.matrix[0][1], result.matrix[0][2])
//      MSPoint resultPoint = MSPointMake(result.matrix[0][0], result.matrix[0][1], result.matrix[0][2]);
//      return resultPoint;
        }        

}

//
//typedef struct DBMatrix DBMatrix;
//


//
//static DBMatrix DBMatrixMutiply(DBMatrix a, DBMatrix b) {
//    DBMatrix result = DBMatrixMake(a.column, b.row);
//    for(NSInteger i = 0; i < a.column; i ++){
//        for(NSInteger j = 0; j < b.row; j ++){
//            for(NSInteger k = 0; k < a.row; k++){
//                result.matrix[i][j] += a.matrix[i][k] * b.matrix[k][j];
//            }
//        }
//    }
//    return result;
//}
//
//static MSPoint MSPointMakeRotation(MSPoint point, MSPoint direction, CGFloat angle) {
////    CGFloat temp1[4] = {direction.x, direction.y, direction.z, 1};
////    DBMatrix directionM = DBMatrixMakeFromArray(1, 4, temp1);
//    if (angle == 0) {
//        return point;
//    }
//    
//    CGFloat temp2[1][4] = {point.x, point.y, point.z, 1};
////    DBMatrix pointM = DBMatrixMakeFromArray(1, 4, *temp2);
//    
//    DBMatrix result = DBMatrixMakeFromArray(1, 4, *temp2);
//    
//    if (direction.z * direction.z + direction.y * direction.y != 0) {
//        CGFloat cos1 = direction.z / sqrt(direction.z * direction.z + direction.y * direction.y);
//        CGFloat sin1 = direction.y / sqrt(direction.z * direction.z + direction.y * direction.y);
//        CGFloat t1[4][4] = {{1, 0, 0, 0}, {0, cos1, sin1, 0}, {0, -sin1, cos1, 0}, {0, 0, 0, 1}};
//        DBMatrix m1 = DBMatrixMakeFromArray(4, 4, *t1);
//        result = DBMatrixMutiply(result, m1);
//    }
//    
//    if (direction.x * direction.x + direction.y * direction.y + direction.z * direction.z != 0) {
//        CGFloat cos2 = sqrt(direction.y * direction.y + direction.z * direction.z) / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//        CGFloat sin2 = -direction.x / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//        CGFloat t2[4][4] = {{cos2, 0, -sin2, 0}, {0, 1, 0, 0}, {sin2, 0, cos2, 0}, {0, 0, 0, 1}};
//        DBMatrix m2 = DBMatrixMakeFromArray(4, 4, *t2);
//        result = DBMatrixMutiply(result, m2);
//    }
//    
//    CGFloat cos3 = cos(angle);
//    CGFloat sin3 = sin(angle);
//    CGFloat t3[4][4] = {{cos3, sin3, 0, 0}, {-sin3, cos3, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}};
//    DBMatrix m3 = DBMatrixMakeFromArray(4, 4, *t3);
//    result = DBMatrixMutiply(result, m3);
//    
//    if (direction.x * direction.x + direction.y * direction.y + direction.z * direction.z != 0) {
//        CGFloat cos2 = sqrt(direction.y * direction.y + direction.z * direction.z) / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//        CGFloat sin2 = -direction.x / sqrt(direction.x * direction.x + direction.y * direction.y + direction.z * direction.z);
//        CGFloat t2_[4][4] = {{cos2, 0, sin2, 0}, {0, 1, 0, 0}, {-sin2, 0, cos2, 0}, {0, 0, 0, 1}};
//        DBMatrix m2_ = DBMatrixMakeFromArray(4, 4, *t2_);
//        result = DBMatrixMutiply(result, m2_);
//    }
//    
//    if (direction.z * direction.z + direction.y * direction.y != 0) {
//        CGFloat cos1 = direction.z / sqrt(direction.z * direction.z + direction.y * direction.y);
//        CGFloat sin1 = direction.y / sqrt(direction.z * direction.z + direction.y * direction.y);
//        CGFloat t1_[4][4] = {{1, 0, 0, 0}, {0, cos1, -sin1, 0}, {0, sin1, cos1, 0}, {0, 0, 0, 1}};
//        DBMatrix m1_ = DBMatrixMakeFromArray(4, 4, *t1_);
//        result = DBMatrixMutiply(result, m1_);
//    }
//    
//    MSPoint resultPoint = MSPointMake(result.matrix[0][0], result.matrix[0][1], result.matrix[0][2]);
//    
//    return resultPoint;
//}

