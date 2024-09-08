package org.rdx.lrpg;

import java.util.*;
import java.io.*;
import java.util.stream.Collectors;

public class JavaWriter {
    public static String pack = "org.test";
    private static int maxPartSize = 6000;
    
    private static String row2str(List<Trn> row) {
        StringBuilder sb = new StringBuilder("new T[] {");
        Iterator<Trn> itrn = row.iterator();
        while(itrn.hasNext()) {
            Trn item = itrn.next();
            if(null == item) {
                sb.append("null");
            } else {
                sb.append(item.toGen());
            }
            if(itrn.hasNext()) {
                sb.append(",");
            }
        }
        return sb.append("};\n").toString();
    }
    
    public static void write(LR1Table table, Grammar gr) {
        String packDir = pack.replaceAll("\\.", "/");
        String outFilePath = App.outDir + packDir + "/";
        String outFilePathImpl = outFilePath + "impl/";
        File outFileDir = new File(outFilePathImpl);
        if(!outFileDir.exists()) {
            Log.info(String.format("mkdir %s", outFilePathImpl));
            outFileDir.mkdirs();
        }
        copyFile(outFilePath, "T.java", "javaT.part0");
        copyFile(outFilePath, "TransitionType.java", "javaTransitionType.part0");
        copyFile(outFilePath, "Syn.java", "javaSyn.part0");
        copyFile(outFilePath, "Lex.java", "javaLex.part0");
        copyFile(outFilePath, "Token.java", "javaToken.part0");
        copyFile(outFilePath, "Type.java", "javaType.part0");
        copyFile(outFilePath, "LrState.java", "javaLrState.part0");
        copyFile(outFilePath, "SDTFunc.java", "javaSDTFunc.part0");
        
        copyFile(outFilePathImpl, "BaseSynImpl.java", "javaBaseSynImpl.part0");
        writeLex(gr, outFilePathImpl,"LexUtil.java");
        writeSyn(table, gr, outFilePathImpl, "SynUtil.java");
        writeTranslator(table, gr, outFilePathImpl, "Translator.java");
    }

    private static void copyFile(String outFilePath, String filePrototypeName, String srcFile) {
        String fullFilePath = outFilePath + filePrototypeName;
        if(App.verbose) {
            Log.info(String.format("write %s", fullFilePath));
        }
        if(new File(fullFilePath).exists()) {
            if(!App.forceRewrite) {
                Log.info(String.format("%s already exist. Skip", fullFilePath));
                return;
            }
        }
        try(FileWriter fr = new FileWriter(fullFilePath);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write(String.format("package %s;\n\n",pack));
            WriterUtil.writeFile2File(srcFile, bw);
        }catch(Exception exc) {
            exc.printStackTrace();
        }
    }
    
    private static void writeSyn(LR1Table table,
                                 Grammar gr,
                                 String outFilePath,
                                 String filePrototypeName) {
        String fullFilePath = outFilePath + filePrototypeName;
        if(App.verbose) {
            Log.info(String.format("write %s", fullFilePath));
        }
        if(new File(fullFilePath).exists()) {
            if(!App.forceRewrite) {
                Log.info(String.format("%s already exist. Skip", fullFilePath));
                return;
            }
        }
        try(FileWriter fr = new FileWriter(fullFilePath);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write(
                String.format("package %s;\n\nimport %s.T;\n",
                              pack,
                              pack.substring(0, pack.length())));
            
            WriterUtil.writeFile2File("java.part0", bw);

            List<String> ord = table.getOrder();
            int tCount = ord.size() * table.getSize();
            bw.write(
                String.format("        T[][] t = new T[%d][%d];\n",
                              table.getOrder().size(),
                              table.getSize()));
            if(tCount > maxPartSize) {
                int parts = tCount / maxPartSize;
                int linesPerFunc = ord.size() / parts;
                if(parts * maxPartSize < tCount) {
                    parts++;
                }
                
                for(int i = 0; i < parts; i++) {
                    bw.write(String.format("        buildLrTable%d(t);\n", i));
                }
                bw.write("        return t;\n    }\n");
                int part = 0;
                int partCount = 0;
                bw.write(String.format("    static void buildLrTable%d(T[][] t) {\n", part++));
                for(int i = 0; i < ord.size(); i++) {
                    String key = ord.get(i);
                    bw.write(String.format("        t[%d] = ", i));
                    bw.write(row2str(table.getTable().get(key)));
                    partCount++;
                    if(partCount == linesPerFunc) {
                        bw.write("    }\n");
                        bw.write(String.format("    static void buildLrTable%d(T[][] t) {\n", part++));
                        partCount=0;
                    }
                }
                
            } else {
                for(int i = 0; i < ord.size(); i++) {
                    String key = ord.get(i);
                    bw.write(String.format("        t[%d] = ", i));
                    bw.write(row2str(table.getTable().get(key)));
                }
            }
            WriterUtil.writeFile2File("java.part1", bw); // gram sym index
            for(int i = 0; i < ord.size(); i++) {
                String key = ord.get(i);
                bw.write(
                    String.format("        tmp.put(\"%s\", Integer.valueOf(%d));\n", key, i));
            }
            
            WriterUtil.writeFile2File("java.part2", bw); //reduce size
            List<BnfItem> bnfList = gr.getBnf();
            bw.write(
                String.format(
                    "        int[] tmp = new int[%d];\n",
                    bnfList.size()));

            for(int i = 0; i < bnfList.size(); i++) {
                BnfItem bnf = bnfList.get(i);
                bw.write(String.format("        tmp[%d] = %d;\n",
                                       i,
                                       bnf.getDefinition().size()));
            }

            WriterUtil.writeFile2File("java.part3", bw); //reduce sym
            bw.write(
                String.format(
                    "        String[] tmp = new String[%d];\n",
                    bnfList.size()));

            for(int i = 0; i < bnfList.size(); i++) {
                BnfItem bnf = bnfList.get(i);
                bw.write(String.format("        tmp[%d] = \"%s\";\n",i, bnf.getReduceTo()));
            }
            
            WriterUtil.writeFile2File("java.part4", bw); //errors
            bw.write(String.format("        tmp.put(\"$\", \"end of stream\");\n"));
            for(int i = 0; i < ord.size(); i++) {
                String key = ord.get(i);
                if(!"$".equals(key)) {
                    bw.write(String.format("        tmp.put(\"%s\", \"%s\");\n", key, key));
                }
            }
            WriterUtil.writeFile2File("java.part5", bw);
           

        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }
    
    private static void writeLex(Grammar gr, String outFilePath, String fileName) {
        String fullFilePath = outFilePath + fileName;
        if(App.verbose) {
            Log.info(String.format("write %s", fullFilePath));
        }
        if(new File(fullFilePath).exists()) {
            if(!App.forceRewrite) {
                Log.info(String.format("%s already exist. Skip", fullFilePath));
                return;
            }
        }
        try(FileWriter fr = new FileWriter(fullFilePath);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write(String.format("package %s;\n",pack));
            WriterUtil.writeFile2File("java1.part0", bw);
            bw.write(
                String.format("        Arrays.asList('%s')",
                              String.join("', '", gr.getSingleSign())));
            WriterUtil.writeFile2File("java1.part1", bw);
            bw.write(String.format("        \"%s\"", String.join("\", \"", gr.getKeywords())));
            WriterUtil.writeFile2File("java1.part2", bw);
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }


    private static void writeTranslator(LR1Table table,
                                        Grammar gr,
                                        String outFilePath,
                                        String fileName) {
        String fullFilePath = outFilePath + fileName;
        if(App.verbose) {
            Log.info(String.format("write %s", fullFilePath));
        }
        if(new File(fullFilePath).exists()) {
            if(!App.forceRewrite) {
                Log.info(String.format("%s already exist. Skip", fullFilePath));
                return;
            }
        }

        writeTranslationScheme(table, gr, fullFilePath);
    }
    
    private static void writeTranslationScheme(LR1Table table,Grammar gr,String fullFilePath) {
        try(FileWriter fr = new FileWriter(fullFilePath);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write(String.format("package %s;\n",pack));
            WriterUtil.writeFile2File("java2.part0", bw);
            List<BnfItem> bnfList = gr.getBnf();
            bw.write(
                String.format("        Map<String, SDTFunc> tmp = new HashMap<>(%d);\n",
                              bnfList.size()));

            List<String> order = table.getOrder();
            Map<String, String> translarionWriteOrder = new HashMap<>();
            for(int i = 0; i < order.size(); i++) {
                List<Trn> line = table.getTable().get(order.get(i));
                for(Trn t : line) {
                    if(null == t
                       || t.getSdtName() == null
                       || translarionWriteOrder.containsKey(t.getSdtName())) {
                        continue;
                    }
                    String descr = order.get(i);
                    if(t.getType() == TrnType.REDUCE) {
                        descr = bnfList.get(t.getValue()).toString();
                    }
                    translarionWriteOrder.put(t.getSdtName(), descr);
                }
            }

            List<String> reordered = new ArrayList<>(translarionWriteOrder.keySet());
            Collections.sort(reordered);
            for(String key : reordered) {
                String[] def = WriterUtil.extractNCC(key);
                String comment = translarionWriteOrder.get(key);
                if(null != def[2]) {
                    comment = gr.getComment(def[2]);
                    if(null == comment) { //only dont use Grammar::validate
                        Log.error(String.format("Comment '%s' not found", def[2]));
                    }
                }
                bw.write(
                    String.format(
                        "        tmp.put(\"%s\", this::%s);  // %s\n",
                        def[0],
                        def[0],
                        comment));
            }
            bw.write("        return tmp;\n");
            WriterUtil.writeFile2File("java2.part1", bw);

            for(String key : reordered) {
                String[] def = WriterUtil.extractNCC(key);
                String code = "        return true;";
                String comment = translarionWriteOrder.get(key);
                String link = "";
                if(null != def[1]) {
                    code = gr.getCode(def[1]);
                    link = " ##" + def[1];
                    if(null == comment) { //only dont use Grammar::validate
                        Log.error(String.format("Code block '%s' not found", def[1]));
                    }
                }
                if(null != def[2]) {
                    comment = gr.getComment(def[2]);
                    if(null == comment) { //only dont use Grammar::validate
                        Log.error(String.format("Comment '%s' not found", def[2]));
                    }
                }

                bw.write(
                    String.format(
                        "    private boolean %s(LrState[] body) { // %s  %s\n%s\n    }\n",
                        def[0],
                        comment,
                        link,
                        code));
            }
            
            WriterUtil.writeFile2File("java2.part2", bw);
            
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }
}
