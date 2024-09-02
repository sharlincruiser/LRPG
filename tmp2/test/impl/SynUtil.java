package test;

import test.T;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

final class SynUtil {
    static T[][] buildLrTable() {
        T[][] t = new T[14][26];
        t[0] = new T[] {T.S(1),null,null,null,null,null,T.S(13),null,T.R(7, "reduceN7"),T.R(5, "reduceN5"),T.R(4, "reduceN4"),T.S(1),T.R(6, "reduceN6"),null,null,null,null,null,T.S(13),null,null,null,T.S(13),null,null,null};
        t[1] = new T[] {null,T.R(9, "reduceN9"),T.R(3, "reduceN3"),T.S(8),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),null,null,null,null,null,T.R(9, "reduceN9"),T.S(8),T.R(3, "reduceN3"),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),T.R(1, "reduceN1"),T.R(2, "reduceN2"),null,T.S(8),T.R(1, "reduceN1"),T.R(2, "reduceN2")};
        t[2] = new T[] {T.S(4),null,null,null,null,null,T.S(16),null,T.R(7, "reduceN7"),T.R(5, "reduceN5"),T.R(4, "reduceN4"),T.S(4),T.R(6, "reduceN6"),null,null,null,null,null,T.S(16),null,null,null,T.S(16),null,null,null};
        t[3] = new T[] {null,T.R(9, "reduceN9"),T.R(3, "reduceN3"),T.S(9),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),null,null,null,null,null,T.R(9, "reduceN9"),T.S(9),T.R(3, "reduceN3"),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),T.R(1, "reduceN1"),T.R(2, "reduceN2"),null,T.S(9),T.R(1, "reduceN1"),T.R(2, "reduceN2")};
        t[4] = new T[] {null,T.R(9, "reduceN9"),T.R(3, "reduceN3"),T.S(10),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),null,null,null,null,null,T.R(9, "reduceN9"),T.S(10),T.R(3, "reduceN3"),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),T.R(1, "reduceN1"),T.R(2, "reduceN2"),null,T.S(10),T.R(1, "reduceN1"),T.R(2, "reduceN2")};
        t[5] = new T[] {T.S(5),null,null,null,null,null,T.S(17),null,T.R(7, "reduceN7"),T.R(5, "reduceN5"),T.R(4, "reduceN4"),T.S(5),T.R(6, "reduceN6"),null,null,null,null,null,T.S(17),null,null,null,T.S(17),null,null,null};
        t[6] = new T[] {T.S(6),null,null,null,null,null,T.S(18),null,T.R(7, "reduceN7"),T.R(5, "reduceN5"),T.R(4, "reduceN4"),T.S(6),T.R(6, "reduceN6"),null,null,null,null,null,T.S(18),null,null,null,T.S(18),null,null,null};
        t[7] = new T[] {null,null,null,null,null,null,null,null,null,null,null,null,null,T.R(9, "reduceN9"),T.S(21),T.R(3, "reduceN3"),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),null,null,null,T.S(25),T.R(1, "reduceN1"),T.R(2, "reduceN2")};
        t[8] = new T[] {T.S(7),null,null,null,null,null,T.S(19),null,T.R(7, "reduceN7"),T.R(5, "reduceN5"),T.R(4, "reduceN4"),T.S(7),T.R(6, "reduceN6"),null,null,null,null,null,T.S(19),null,null,null,T.S(19),null,null,null};
        t[9] = new T[] {null,T.R(9, "reduceN9"),T.R(3, "reduceN3"),T.S(12),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),null,null,null,null,null,T.R(9, "reduceN9"),T.S(12),T.R(3, "reduceN3"),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),T.R(1, "reduceN1"),T.R(2, "reduceN2"),null,T.S(12),T.R(1, "reduceN1"),T.R(2, "reduceN2")};
        t[10] = new T[] {null,T.R(9, "reduceN9"),T.R(3, "reduceN3"),T.A(),T.R(10, "reduceN10"),T.R(11, "reduceN11"),null,T.R(8, "reduceN8"),null,null,null,null,null,null,null,null,null,null,null,null,T.R(1, "reduceN1"),T.R(2, "reduceN2"),null,null,null,null};
        t[11] = new T[] {T.G(3),null,null,null,null,null,T.G(14),null,null,null,null,T.G(20),null,null,null,null,null,null,T.G(23),null,null,null,T.G(24),null,null,null};
        t[12] = new T[] {T.G(2),null,null,null,null,null,T.G(15),null,null,null,null,T.G(2),null,null,null,null,null,null,T.G(15),null,null,null,T.G(15),null,null,null};
        t[13] = new T[] {null,null,null,T.G(11),null,null,null,null,null,null,null,null,null,null,T.G(22),null,null,null,null,null,T.G(11),null,null,T.G(22),T.G(22),null};
    }

    static Map<String, Integer> buildGsIndex() {
        Map<String, Integer> tmp = new HashMap<>();
        tmp.put("STR", Integer.valueOf(0));
        tmp.put("not", Integer.valueOf(1));
        tmp.put("FLOAT", Integer.valueOf(2));
        tmp.put("or", Integer.valueOf(3));
        tmp.put("and", Integer.valueOf(4));
        tmp.put("NUM", Integer.valueOf(5));
        tmp.put("(", Integer.valueOf(6));
        tmp.put(")", Integer.valueOf(7));
        tmp.put("ID", Integer.valueOf(8));
        tmp.put("=", Integer.valueOf(9));
        tmp.put("$", Integer.valueOf(10));
        tmp.put("sentence", Integer.valueOf(11));
        tmp.put("Val", Integer.valueOf(12));
        tmp.put("logic", Integer.valueOf(13));
        return tmp;
    }
    
    static int[] buildReduceSizeList() {

        int[] tmp = new int[12];
        tmp[0] = 1;
        tmp[1] = 3;
        tmp[2] = 3;
        tmp[3] = 1;
        tmp[4] = 1;
        tmp[5] = 1;
        tmp[6] = 1;
        tmp[7] = 1;
        tmp[8] = 1;
        tmp[9] = 1;
        tmp[10] = 1;
        tmp[11] = 1;
        return tmp;
    }
    
    static String[] buildReduceSymList() {
        String[] tmp = new String[12];
        tmp[0] = "S'";
        tmp[1] = "sentence";
        tmp[2] = "sentence";
        tmp[3] = "sentence";
        tmp[4] = "logic";
        tmp[5] = "logic";
        tmp[6] = "logic";
        tmp[7] = "logic";
        tmp[8] = "Val";
        tmp[9] = "Val";
        tmp[10] = "Val";
        tmp[11] = "Val";
        return tmp;
    }

    static Map<String, String> buildErrors() {
        Map<String, String> tmp = new HashMap<>();
        tmp.put("$", "end of stream");
        tmp.put("STR", "STR");
        tmp.put("not", "not");
        tmp.put("FLOAT", "FLOAT");
        tmp.put("or", "or");
        tmp.put("and", "and");
        tmp.put("NUM", "NUM");
        tmp.put("(", "(");
        tmp.put(")", ")");
        tmp.put("ID", "ID");
        tmp.put("=", "=");
        tmp.put("sentence", "sentence");
        tmp.put("Val", "Val");
        tmp.put("logic", "logic");
        return tmp;
    }
}
