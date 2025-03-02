package org.rdx.lrpg;

import java.io.*;
import java.util.*;

public class BnfScanner {
    public static Builder scan(String filename) {
        if(! new File(filename).exists()) {
            Log.info(String.format("%s not found", filename));
            return null;
        }

        int lineConunter = 1;
        Builder bld = new Builder();
        String left = null;
        StringBuilder codeBody = null;
        String codeName = null;
        GScanMode mode = GScanMode.MAIN;
        
        try (InputStream in = new FileInputStream(filename);
             InputStreamReader isr = new InputStreamReader(in);
             BufferedReader reader = new BufferedReader(isr)) {
            String ln = reader.readLine();
            while(null != ln) {
                int startComment = ln.indexOf("##");
                if(ln.trim().isEmpty() || 0 == startComment) { // first ## comment line
                    ln = reader.readLine();
                    lineConunter++;
                    continue;
                }
                if(startComment > 0) {
                    ln = ln.substring(0, startComment);
                }
                
                switch(mode) {
                case MAIN: {
                    if(ln.startsWith("~code:")) {
                        mode = GScanMode.CODE;
                        codeName = ln.substring(6).trim();
                        break;
                    }

                    ln = ln.trim();
                    if(ln.equals("~lex:")) {
                        mode = GScanMode.LEX;
                        break;
                    }
                
                    String[] kw = ln.split("::=");
                    String right = null;
                    if(kw.length == 2) {
                        left = kw[0].trim();
                        right = kw[1].trim();
                    } else if(kw.length == 1) {
                        right = kw[0].trim();
                    } else {
                        Log.error(String.format("Error at line %d", lineConunter));
                        return null;
                    }

                    for(String item : right.split("\\|")) {
                        item = item.trim();
                        if(item.isEmpty()) {
                            continue;
                        }
                        AnnotatedProduction ap = AnnotatedProduction.of(item);
                        if(null == ap) {
                            return null;
                        }
                        bld.sym(left).mean(ap);
                    }
                    break;
                }
                case CODE: {
                    if(ln.startsWith("~code: end")) {
                        bld.addCode(codeName, codeBody.toString());
                        codeBody = null;
                        codeBody = null;
                        mode = GScanMode.MAIN;
                        break;
                    }
                    if(ln.startsWith("~code:")) {
                        Log.error(String.format("Code block '%s' not ended properly", codeName));
                        return null;
                    }
                    if(null != codeBody) {
                        codeBody.append('\n').append(ln);
                    } else {
                        codeBody = new StringBuilder(ln);
                    }
                    break;
                }
                case LEX: {
                    ln = ln.trim();
                    if(ln.equals("~lex: end")) {
                        mode = GScanMode.MAIN;
                        break;
                    }
                    if(ln.startsWith("KEYWORDS")) {
                        // KEYWORDS:CLASS для указания подмножеством какого типа токенов являются ключевые слова
                        int eqOff = ln.indexOf("=");
                        String kwsdef = ln.substring(0, eqOff).trim();
                        int colon = kwsdef.indexOf(':');
                        if(colon > 0) {
                            bld.kwSubset(kwsdef.substring(colon + 1).trim());
                        }
                        Arrays.stream(ln.substring(eqOff + 1).trim().split(" ")).forEach(bld::keyword);
                        break;
                    }
                    if(ln.startsWith("SINGLE")) {
                        int eqOff = ln.indexOf("=");
                        Arrays.stream(ln.substring(eqOff + 1).trim().split(" ")).forEach(bld::single);
                        break;
                    }

                    if(ln.startsWith("CLASS")) {
                        int eqOff = ln.indexOf("=");
                        Arrays.stream(ln.substring(eqOff + 1).trim().split(" ")).forEach(bld::symClass);
                        break;
                    }

                    int eqSepPos = ln.indexOf("=");
                    String lexNam = ln.substring(0, eqSepPos).trim();
                    String lexDefStr = ln.substring(eqSepPos + 1).trim();
                    bld.addLexDef(lexNam, lexDefStr);
                }
                }
                    
                ln = reader.readLine();
                lineConunter++;
            }
        } catch(Exception exc) {
            Log.error(String.format("Error at line %d", lineConunter));
            exc.printStackTrace();
            return null;
        }

        return bld;
    }
}
