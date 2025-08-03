package org.rdx.lrpg.writer.java;

import org.rdx.lrpg.*;

import java.util.*;
import java.io.*;
import java.util.stream.Collectors;

import static org.rdx.lrpg.writer.Const.*;

public class JavaWriter {
    public static String pack = "org.test";
    private static int maxPartSize = 5000;
    
    private static String row2str(List<Trn> row, Grammar gr) {
        StringBuilder sb = new StringBuilder("new T[] {");
        Iterator<Trn> itrn = row.iterator();
        while(itrn.hasNext()) {
            Trn item = itrn.next();
            if(null == item) {
                sb.append("null");
            } else {
                Integer i = gr.getSdtIndex(item.getSdtName());
                sb.append(item.toGen(i));
            }
            if(itrn.hasNext()) {
                sb.append(",");
            }
        }
        return sb.append("};\n").toString();
    }

    public static void writeLexer(Grammar gr, LexGenerator lg) {
        String packDir = pack.replaceAll("\\.", "/");
        String baseFilePath = App.outDir + "src/main/java/" + packDir + "/";
        String lexerFilePath = baseFilePath + "lex/";
        String lexerFilePathImpl = lexerFilePath + "impl/";
        String lexerFilePathUtil = lexerFilePath + "util/";
        WriterUtil.checkAndCreateDirs(lexerFilePathImpl);
        WriterUtil.checkAndCreateDirs(lexerFilePathUtil);

        String packageLex = pack + ".lex";
        String packageLexImpl = pack + ".lex.impl";
        String packageLexUtil = pack + ".lex.util";

        // общая часть но пусть будет тут
        writeGradle(App.outDir+"/build.gradle", pack);
        copyFile(baseFilePath, "VerboseLevel.java", "VerboseLevel.part0");
        //--
        
        copyFile(lexerFilePath, "LexDefinition.java", "LexDefinition.part0",packageLex);
        copyFile(lexerFilePath, "Lex.java", "Lex.part0",packageLex,
                  new String[]{
                     packageLexImpl + ".LexEngine",
                     pack+".VerboseLevel",
                     packageLexUtil+".LexUtil"
                  });
        copyFile(lexerFilePath, "Token.java", "Token.part0",packageLex);
        copyFile(lexerFilePath, "LexStateBuilder.java", "LexStateBuilder.part0",packageLex,
                 new String[]{
                     packageLexImpl+".NextLexStateImpl",
                     packageLexImpl+".ErrorLexStateImpl",
                     packageLexImpl+".EpsilonLexStateImpl"
                 });
        copyFile(lexerFilePath, "LexState.java", "LexState.part0",packageLex,
                 new String[]{
                     packageLexImpl+".ErrorLexStateImpl",
                     packageLexImpl+".SelfLexStateImpl"
                 });
        copyFile(lexerFilePath, "State.java", "State.part0",packageLex);
        copyFile(lexerFilePath, "LexPair.java", "LexPair.part0",packageLex);
        copyFile(lexerFilePath, "CharInput.java", "CharInput.part0",packageLex,
                 new String[]{
                     packageLexImpl+".CharInputImpl",
                     packageLexImpl+".StubCharInputImpl"
                 });
        copyFile(lexerFilePath, "LexFunction.java", "LexFunction.part0",packageLex,
                 new String[]{
                     packageLexImpl+".RangeLexFunctionImpl",
                     packageLexImpl+".SymLexFunctionImpl",
                     packageLexImpl+".NotSymLexFunctionImpl",
                     packageLexImpl+".OrLexFunctionImpl",
                     packageLexImpl+".AndLexFunctionImpl",
                     packageLexImpl+".AnyLexFunctionImpl",
                     packageLexImpl+".NotLexFunctionImpl"
                 });

        copyFile(lexerFilePathImpl, "SelfLexStateImpl.java", "SelfLexStateImpl.part0",packageLexImpl,
                 new String[]{
                     packageLex+".Type",
                     packageLex+".State",
                     packageLex+".LexPair",
                     packageLex+".LexState"
                 });
        copyFile(lexerFilePathImpl,"ErrorLexStateImpl.java","ErrorLexStateImpl.part0",packageLexImpl,
                 new String[]{
                     packageLex+".Type",
                     packageLex+".State",
                     packageLex+".LexPair",
                     packageLex+".LexState"
                 });
        copyFile(lexerFilePathImpl, "NextLexStateImpl.java", "NextLexStateImpl.part0",packageLexImpl,
                 new String[]{
                     packageLex+".Type",
                     packageLex+".State",
                     packageLex+".LexPair",
                     packageLex+".LexState",
                     packageLex+".CharInput"
                 });

         copyFile(lexerFilePathImpl, "EpsilonLexStateImpl.java", "EpsilonLexStateImpl.part0",packageLexImpl,
                 new String[]{
                     packageLex+".Type",
                     packageLex+".State",
                     packageLex+".LexPair",
                     packageLex+".LexState",
                     packageLex+".CharInput"
                 });
        
        copyFile(lexerFilePathImpl,"OrLexFunctionImpl.java","OrLexFunctionImpl.part0",packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        copyFile(lexerFilePathImpl,"AndLexFunctionImpl.java","AndLexFunctionImpl.part0",packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        copyFile(lexerFilePathImpl, "RangeLexFunctionImpl.java", "RangeLexFunctionImpl.part0",
                 packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        copyFile(lexerFilePathImpl, "SymLexFunctionImpl.java", "SymLexFunctionImpl.part0",
                 packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        copyFile(lexerFilePathImpl, "NotSymLexFunctionImpl.java", "NotSymLexFunctionImpl.part0",
                 packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        copyFile(lexerFilePathImpl, "NotLexFunctionImpl.java", "NotLexFunctionImpl.part0",
                  packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        copyFile(lexerFilePathImpl, "AnyLexFunctionImpl.java", "AnyLexFunctionImpl.part0",
                  packageLexImpl,
                 new String[]{
                     packageLex+".LexFunction"
                 });
        
        copyFile(lexerFilePathImpl, "CharInputImpl.java", "CharInputImpl.part0",
                  packageLexImpl,
                 new String[]{
                     packageLex+".CharInput"
                 });
         copyFile(lexerFilePathImpl, "StubCharInputImpl.java", "StubCharInputImpl.part0",
                  packageLexImpl,
                 new String[]{
                     packageLex+".CharInput"
                 });
        
        writeLexEngine(lg, lexerFilePathImpl,packageLexImpl,
                       new String[]{
                           packageLex + ".Lex",
                           packageLex + ".State",
                           packageLex + ".Type",
                           packageLex + ".LexState",
                           packageLex + ".Token",
                           packageLex + ".CharInput",
                           packageLex + ".LexStateBuilder",
                           packageLexUtil+".LexUtil",
                           pack+".VerboseLevel"
                       });
        writeLexType(gr, lexerFilePath, packageLex);
        writeLexUtil(gr, lg, lexerFilePathUtil, packageLexUtil,
                     new String[]{
                         packageLex+".*"
                     });
        
    }

    public static void writeParser(LR1Table table, Grammar gr, List<Set<Lr1Item>> lr1set) {
        String packDir = pack.replaceAll("\\.", "/");
        String baseFilePath = App.outDir + "/src/main/java/" + packDir + "/";
        String parserFilePath = baseFilePath + "syn/";
        String parserFilePathImpl =  parserFilePath + "impl/";
        WriterUtil.checkAndCreateDirs(parserFilePathImpl);
        
        String packageSyn = pack + ".syn";
        String packageSynImpl = pack + ".syn.impl";
        String packageLex = pack + ".lex";
        String packageLexImpl = pack + ".lex.impl";
        String packageLexUtil = pack + ".lex.util";
        
        copyFile(baseFilePath, "Compiler.java", "Compiler.part0", pack,
                 new String[]{
                     packageLex + ".Lex",
                     packageLex + ".CharInput",
                     packageSyn + ".Syn"
                 });
        
        copyFile(parserFilePath, "ErrorHandler.java", "ErrorHandler.part0", packageSyn,
                  new String[]{
                     packageLex + ".Lex",
                     packageLex + ".Token"
                  });
        copyFile(parserFilePath, "T.java", "T.part0", packageSyn);
        copyFile(parserFilePath, "TransitionType.java", "TransitionType.part0", packageSyn);
        copyFile(parserFilePath, "Syn.java", "Syn.part0", packageSyn,
                  new String[]{
                     pack + ".VerboseLevel",
                     packageLex + ".Lex",
                     packageSynImpl + ".Translator"
                  });
        copyFile(parserFilePath, "LrState.java", "LrState.part0", packageSyn);
        copyFile(parserFilePath, "SDTFunc.java", "SDTFunc.part0", packageSyn,
                 new String[]{
                     packageLex + ".Token"
                 });
        copyFile(parserFilePathImpl, "BaseSynImpl.java", "BaseSynImpl.part0", packageSynImpl,
                 new String[]{
                     pack + ".VerboseLevel",
                     packageSyn + ".*",
                     packageLex + ".Lex",
                     packageLex + ".Token"
                 });
        writeSynUtil(table,
                     gr,
                     parserFilePathImpl,
                     "SynUtil.java",
                     packageSynImpl,
                     new String[]{
                         packageSyn+".T",
                         packageSyn+".ErrorHandler",
                         packageSyn+".LrState"
                     });
        writeTranslator(table,
                        gr,
                        parserFilePathImpl,
                        "Translator.java",
                        packageSynImpl,
                        new String[]{
                            packageSyn+".*",
                            packageLex + ".Token"
                        });
    }

    private static void copyFile(String outFilePath,
                                 String filePrototypeName,
                                 String srcFile) {
        copyFile(outFilePath, filePrototypeName, srcFile, pack, null);
    }

    private static void copyFile(String outFilePath,
                                 String filePrototypeName,
                                 String srcFile,
                                 String packageStr) {
        copyFile(outFilePath, filePrototypeName, srcFile, packageStr, null);
    }
    private static void copyFile(String outFilePath,
                                 String filePrototypeName,
                                 String srcFile,
                                 String packageStr,
                                 String[] imports) {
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
            bw.write(generatedBy);
            bw.write(String.format("package %s;\n\n",packageStr));
            if(null != imports) {
                for(String item : imports) {
                    bw.write(String.format("import %s;\n",item));
                }
                bw.write("\n");
            }
            WriterUtil.writeFile2File("java/"+srcFile, bw);
        }catch(Exception exc) {
            exc.printStackTrace();
        }
    }
    
    private static void writeSynUtil(LR1Table table,
                                     Grammar gr,
                                     String outFilePath,
                                     String filePrototypeName,
                                     String packageStr,
                                     String[] imports) {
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
            bw.write(generatedBy);
            bw.write(String.format("package %s;\n\n",packageStr));
            if(null != imports) {
                for(String item : imports) {
                    bw.write(String.format("import %s;\n",item));
                }
                bw.write("\n");
            }
            
            WriterUtil.writeFile2File("java/SynUtil.part0", bw);

            List<String> ord = table.getOrder();
            int tCount = ord.size() * table.getSize();
            bw.write(
                String.format("        T[][] t = new T[%d][%d];\n",
                              table.getOrder().size(),
                              table.getSize()));
            if(tCount > maxPartSize) {
                int parts = tCount / maxPartSize + 1;
                int linesPerFunc = ord.size() / parts + 1;
                
                for(int i = 0; i < parts; i++) {
                    bw.write(String.format("        buildLrTable%d(t);\n", i));
                }
                bw.write("        return t;\n    }\n");
                int part = 0;
                int partCount = 0;
                bw.write(String.format("    static void buildLrTable%d(T[][] t) {\n", part++));
                for(int i = 0; i < ord.size(); i++) {
                    if(partCount == linesPerFunc) {
                        bw.write("    }\n");
                        bw.write(String.format("    static void buildLrTable%d(T[][] t) {\n", part++));
                        partCount=0;
                    }
                    String key = ord.get(i);
                    bw.write(String.format("        t[%d] = ", i));
                    bw.write(row2str(table.getTable().get(key), gr));
                    partCount++;
                }
                
            } else {
                for(int i = 0; i < ord.size(); i++) {
                    String key = ord.get(i);
                    bw.write(String.format("        t[%d] = ", i));
                    bw.write(row2str(table.getTable().get(key), gr));
                }
            }
            WriterUtil.writeFile2File("java/SynUtil.part1", bw); // gram sym index
            for(int i = 0; i < ord.size(); i++) {
                String key = ord.get(i);
                bw.write(
                    String.format("        tmp.put(\"%s\", Integer.valueOf(%d));\n", key, i));
            }
            
            WriterUtil.writeFile2File("java/SynUtil.part2", bw); //reduce size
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

            WriterUtil.writeFile2File("java/SynUtil.part3", bw); //reduce sym
            bw.write(
                String.format(
                    "        String[] tmp = new String[%d];\n",
                    bnfList.size()));

            for(int i = 0; i < bnfList.size(); i++) {
                BnfItem bnf = bnfList.get(i);
                bw.write(String.format("        tmp[%d] = \"%s\";\n",i, bnf.getReduceTo()));
            }
            
            WriterUtil.writeFile2File("java/SynUtil.part4", bw); //errors
            bw.write(String.format("        tmp.put(\"$\", \"end of stream\");\n"));
            for(int i = 0; i < ord.size(); i++) {
                String key = ord.get(i);
                if(!"$".equals(key)) {
                    bw.write(String.format("        tmp.put(\"%s\", \"%s\");\n", key, key));
                }
            }

            WriterUtil.writeFile2File("java/SynUtil.part5", bw);
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }

    private static void writeLexEngine(LexGenerator lg,
                                       String outFilePath,
                                       String packageStr,
                                       String[] imports) {
        String fullFilePath = outFilePath + "LexEngine.java";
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
            bw.write(generatedBy);
            bw.write(String.format("package %s;\n\n",packageStr));
            if(null != imports) {
                for(String item : imports) {
                    bw.write(String.format("import %s;\n",item));
                }
                bw.write("\n");
            }
            WriterUtil.writeFile2File("java/LexEngine.part0", bw);
            if(lg.getKwSubset() != null) {
                bw.write(
                    String.format("                    if(Type.%s == this.accept.name() && LexUtil.keywords.contains(rst)) {\n", lg.getKwSubset()));
                bw.write("                        return Token.of(Type.KW, rst);\n");
                bw.write("                    }\n");
            }
            
            WriterUtil.writeFile2File("java/LexEngine.part1", bw);
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }
    
    private static void writeLexType(Grammar gr, String outFilePath, String packageStr) {
        String fullFilePath = outFilePath + "Type.java";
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
            bw.write(generatedBy);
            bw.write(String.format("package %s;\n\n", packageStr));
            WriterUtil.writeFile2File("java/Type.part0", bw);
            bw.write("    \n");
            bw.write(String.join(",\n    ", gr.getSClass()));
            bw.write("\n}");
        } catch(Exception exc) {
            exc.printStackTrace();
        }
     }
    private static void writeLexUtil(Grammar gr,
                                     LexGenerator lg,
                                     String outFilePath,
                                     String packageStr,
                                     String[] imports) {
        String fullFilePath = outFilePath + "LexUtil.java";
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
            bw.write(generatedBy);
            bw.write(String.format("package %s;\n\n",packageStr));
            if(null != imports) {
                for(String item : imports) {
                    bw.write(String.format("import %s;\n",item));
                }
                bw.write("\n");
            }
            String api = pack.substring(0, pack.lastIndexOf('.'));

            WriterUtil.writeFile2File("java/LexUtil.part0", bw);
            bw.write(
                String.format("    public static final char[] single = new char[]{'%s'};\n",
                              String.join("', '", gr.getSingleSign())));
            
            WriterUtil.writeFile2File("java/LexUtil.part1", bw);
            bw.write(String.format("        \"%s\"", String.join("\", \"", gr.getKeywords())));
            bw.write("\n                     ));\n");
            // взять все первые символы из начала комментария.
            // если их 1 то процедура одна и отсутствует suspicionComment
            // иначе другая и присутствует suspicionComment
            // если есть блочный комментарий - записать не нули в соотв поля
            if(lg.getCommentDef() == null) {
                bw.write("    public static final String commentLine = null;\n");
                bw.write("    public static final String commentStartBlock = null;\n");
                bw.write("    public static final String commentEndBlock = null;\n");
                bw.write("    public static boolean suspectComment(char c) {\n");
                bw.write("        return false;\n");
                bw.write("    }\n");
                
            } else {
                Set<String> cbegin = new HashSet<>();
                for(String s : lg.getCommentDef()) {
                    cbegin.add(String.valueOf(s.charAt(0)));
                }
                String aCmt = "null";
                String bCmt = "null";
                String cCmt = "null";
                
                for(String s : lg.getCommentDef()) {
                    int pos = s.indexOf(" ");
                    if(pos < 0) {
                        aCmt = "\""+s+"\"";
                    } else {
                        bCmt = "\""+s.substring(0, pos)+"\"";
                        cCmt = "\""+s.substring(pos + 1)+"\"";
                    }
                }
                 bw.write("    public static final String commentLine = ");
                 bw.write(aCmt);
                 bw.write(";\n    public static final String commentStartBlock = ");
                 bw.write(bCmt);
                 bw.write(";\n    public static final String commentEndBlock = ");
                 bw.write(cCmt);
                 bw.write(";\n");
                 
                if(cbegin.size() == 1) {
                    bw.write("    public static boolean suspectComment(char c) {\n");
                    bw.write("        return '");
                    bw.write(String.valueOf(lg.getCommentDef().get(0).charAt(0)));
                    bw.write("' == c;\n");
                    bw.write("    }\n");
                } else { // > 1
                    bw.write("    private static final char[] suspicionComment = new char[]{'");
                    bw.write(String.join("','", cbegin));
                    bw.write("'};\n");
                    bw.write("    public static boolean suspectComment(char c) {\n");
                    bw.write("        for(int i = 0; i < suspicionComment.length; i++) {\n");
                    bw.write("            if(suspicionComment[i] == c) {\n");
                    bw.write("                return true;\n");
                    bw.write("            }\n");
                    bw.write("        }\n");
                    bw.write("        return false;\n");
                    bw.write("    }\n");
                }
            }
            
            WriterUtil.writeFile2File("java/LexUtil.part2", bw);
            for(SSA line : lg.getCodeSequence()) {
                if(App.verbose) {
                    bw.write("        " + line.gen(JavaWriter::javaComment) + "\n");
                } else {
                    bw.write("        " + line.gen() + "\n");
                }
            }
            WriterUtil.writeFile2File("java/LexUtil.part3", bw);
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }

    private static String javaComment(String src) {
        return "  // " + src;
    }

    private static void writeTranslator(LR1Table table,
                                        Grammar gr,
                                        String outFilePath,
                                        String fileName,
                                        String packageStr,
                                        String[] imports) {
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

        writeTranslationScheme(table, gr, fullFilePath, packageStr, imports);
    }
    
    private static void writeTranslationScheme(LR1Table table,
                                               Grammar gr,
                                               String fullFilePath,
                                               String packageStr,
                                               String[] imports) {
        try(FileWriter fr = new FileWriter(fullFilePath);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write(generatedBy);
            bw.write(String.format("package %s;\n",packageStr));
            if(null != imports) {
                for(String item : imports) {
                    bw.write(String.format("import %s;\n",item));
                }
                bw.write("\n");
            }
            WriterUtil.writeFile2File("java/Translator.part0", bw);
            List<BnfItem> bnfList = gr.getBnf();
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

            bw.write(
                String.format("        SDTFunc[] tmp = new SDTFunc[%d];\n",
                              reordered.size()));
            for(String key : reordered) {
                bw.write(
                    String.format(
                        "        tmp[%d] = this::%s;\n",
                        gr.getSdtIndex(key),
                        key));
            }
            bw.write("        return tmp;\n");
            WriterUtil.writeFile2File("java/Translator.part1", bw);

            for(String key : reordered) {
                String code = gr.getCode(key);
                if(null == code) {
                    code = "        return true;";
                }

                bw.write(
                    String.format(
                        "    private boolean %s(LrState[] body, Token lookahead) {\n%s\n    }\n",
                        key,
                        code));
            }
            
            WriterUtil.writeFile2File("java/Translator.part2", bw);
            
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }

    private static void writeGradle(String fullFilePath, String packageStr) {
        try(FileWriter fr = new FileWriter(fullFilePath);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write(generatedBy);
            WriterUtil.writeFile2File("java/gradle.part0", bw);
            bw.write(packageStr);
            WriterUtil.writeFile2File("java/gradle.part1", bw);
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }
}
