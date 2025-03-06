package org.rdx.lrpg;

import org.rdx.lrpg.writer.java.JavaWriter;

import java.util.*;
import java.io.*;
import java.util.stream.Collectors;

public class App {
    public static boolean verbose = false;
    public static String outDir = "./";
    public static boolean forceRewrite = false;

    private static boolean lalr = false;
    private static boolean tableOptimize = false;
    private static boolean validateOnly = false;
    private static String bnfFile = null;
    private static boolean genJava = false;
    private static String javaOutFile;
    private static LrFlags flags;

    private static void printUsage() {
        Log.info("Usage: <jar> <--bnf> bnf_file [params]\n\n");
        Log.info("       --bnf       filename - grammar description file:");
        Log.info("       params are:");
        Log.info("       -d          debug on");
        Log.info("       -o          try to optimize table(senseless at this time)");
        Log.info("       -v          verbose");
        Log.info("       -f          rewrite output");
        Log.info("       --vo        validate only");
        Log.info("       --lalr      generate LALR(1) table instead of LR(1) by default");
        Log.info("       --force-tng generate postfix SDT names anyway");
        Log.info("       --java      java package");
        Log.info("       --out       directory to write file");
        Log.info("       --no-app    write part of existing sources. not standalone application");
    }
    
    public static void main(String[] args) {
        int state = 0;
        LrFlags.Builder flagsB = LrFlags.builder();
        for(String p : args) {
            switch(state) {
            case 0: {// single param. flag
                if("-d".equals(p)) {
                    Log.debug = true;
                } else if("-o".equals(p)) {
                    tableOptimize = true;
                } else if("-v".equals(p)) {
                    verbose = true;
                } else if("-f".equals(p)) {
                    forceRewrite = true;
                } else if("--vo".equals(p)) {
                    validateOnly = true;
                } else if("--lalr".equals(p)) {
                    lalr = true;
                } else if("--force-tng".equals(p)) {
                    flagsB.forcePtng(true);
                } else if("--java".equals(p)) {
                    genJava = true;
                    state = 1;
                } else if("--out".equals(p)) {
                    state = 2;
                } else if("--bnf".equals(p)) {
                    state = 3;
                } else if("--help".equals(p) || "-h".equals(p)) {
                    printUsage();
                    return;
                } else {
                    Log.info(String.format("Unknown parameter: %s", p));
                    printUsage();
                    return;
                }
                break;
            }
            case 1: { // --pack
                String tmp = p.trim();
                JavaWriter.pack = tmp;
                state = 0;
                break;
            }
            case 2: { // --out
                outDir = p.trim();
                if('/' != outDir.charAt(outDir.length() - 1)) {
                    outDir = outDir + "/";
                }
                state = 0;
                break;
            }
            case 3: {  // --bnf
                bnfFile = p.trim();
                state = 0;
                break;
            }
            }
        }
        if(null == bnfFile) {
            printUsage();
            return;
        }

        Builder b = BnfScanner.scan(bnfFile);
        if(null == b) {
            Log.error("Bnf scan fail");
            return;
        }

        LexGenerator lg = b.buildLex();
        if(null == lg) {
            return;
        }

        Grammar g = b.buildGrammar();
        if(null == g) {
            return;
        }

        boolean isValixLex = lg.generate().validate();
        boolean isValidGrammar = g.validate();
        if(validateOnly) {
            if(isValidGrammar && isValixLex) {
                Log.info("Ok");
            }
            if(verbose) {
                LrInfo.write(g);
            }
            return;
        }
        if(!isValidGrammar || !isValixLex) {
            return;
        }

        // TODO отделить генерацию java под опцию
        genLexer(g, lg);
        genParser(g, flagsB.build());
    }

    private static void genParser(Grammar ng, LrFlags flags) {
        Algo algo = null;
        if(lalr) {
            algo = Algo.lalr1(ng, flags);
        } else {
            algo = Algo.lr1(ng, flags);
        }
        
        List<Set<Lr1Item>> lr1set = algo.buildLrSet();
        if(lr1set.isEmpty()) {
            Log.error("Set of Point set is empty");
            return;
        }

        LR1Table t = algo.buildLrTable(lr1set);
        if(null == t) {
            if(verbose) {
                LrInfo.write(ng, lr1set, null, null);
            }
            return;
        }
        
        if(tableOptimize) {
            t = algo.tableCompactify(t);
        }

        if(genJava) {
            JavaWriter.writeParser(t, ng, lr1set);
        }
        
        if(verbose) {
            List<LR1Link> links = algo.buildLrLinks(lr1set);
            if(links.isEmpty()) {
                Log.error("Links cannot be evaluated");
            }
            Log.info(String.format("write LR(1) details"));
            LrInfo.write(ng, lr1set, links, t);
        }
    }

    private static void genLexer(Grammar ng, LexGenerator lg) {
        if(!genJava) {
            return;
        }
        JavaWriter.writeLexer(ng, lg);
    }
}
