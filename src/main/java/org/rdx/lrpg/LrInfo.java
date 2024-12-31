package org.rdx.lrpg;

import java.util.*;
import java.io.*;
import java.util.stream.Collectors;

public class LrInfo {
    public static void write(Grammar ng) {
        try(FileWriter fr = new FileWriter("table.html");
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write("<html><head><style>table, th, td {  border: 1px solid black;  border-collapse: collapse;}th, td {padding-left: 15px;padding-right: 15px;}</style></head><body>");
            printBnf(bw, ng);
            bw.write("</body></html>");
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }
    
    public static void write(Grammar ng,
                             List<Set<Lr1Item>> lr1set,
                             List<LR1Link> links,
                             LR1Table t) {
        if(null != lr1set && null != links) {
            printFsm(lr1set, links);
        }
        try(FileWriter fr = new FileWriter("table.html");
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write("<html><head><style>table, th, td {  border: 1px solid black;  border-collapse: collapse;}th, td {padding-left: 15px;padding-right: 15px;}</style></head><body>");
            printBnf(bw, ng);
            if(null != lr1set) {
                printItemSet(bw, lr1set);
            }
            if(null != t) {
                printTable(bw, t);
            }
            bw.write("</body></html>");
        } catch(Exception exc) {
            exc.printStackTrace();
        }

        try(FileWriter fr = new FileWriter("table.csv");
            BufferedWriter bw = new BufferedWriter(fr)) {
            if(null != t) {
                printTableCsv(bw, t);
            }
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }

    public static void printItemSet(String fname, List<Set<Lr1Item>> lr1set) {
        try(FileWriter fr = new FileWriter(fname);
            BufferedWriter bw = new BufferedWriter(fr)) {
            bw.write("<html><head><style>table, th, td {  border: 1px solid black;  border-collapse: collapse;}th, td {padding-left: 15px;padding-right: 15px;}</style></head><body>");
            printItemSet(bw, lr1set);
            bw.write("</body></html>");
        } catch(Exception exc) {
            exc.printStackTrace();
        } 
    }
    
    private static void printItemSet(BufferedWriter w, List<Set<Lr1Item>> lr1set) throws Exception {
        w.write("<p><dl>\n");
        for(int i = 0; i < lr1set.size(); i++) {
            Set<Lr1Item> s = lr1set.get(i);
            w.write(String.format("<dt><h3>I%d:</h3></dt>\n", i));
            for(Lr1Item lr : s) {
                w.write(String.format("<dd style=\"font-family: 'Courier New', monospace;\">%s</dd>\n", lr.toHtmlString()));
            }
        }
        w.write("</dl></p>\n");
    }

    private static void printFsm(List<Set<Lr1Item>> lr1set, List<LR1Link> links) {
        List<String> labels = new ArrayList<>();
        for(int i = 0; i < lr1set.size(); i++) {
            StringBuilder label = new StringBuilder(String.format("I%d\n", i));
            for(Lr1Item lr : lr1set.get(i)) {
                label.append(lr.toString()).append("\n");
            }
            labels.add(label.toString());
        }

        try(FileWriter fw = new FileWriter("fsm.dot");
            BufferedWriter br = new BufferedWriter(fw)) {
            br.write("strict digraph {\nnode [shape=rectangle fontsize=\"10\"]");
            for(int i = 0; i < labels.size(); i++) {
                br.write(String.format("\nI%d [label=\"%s\"]", i, labels.get(i)));
            }
            br.write("\n");
            for(LR1Link x : links) {
                br.write(x.toDot());
            }
            br.write("}");
        } catch(Exception exc) {
            exc.printStackTrace();
        }
    }

    private static void printBnf(BufferedWriter br,  Grammar ng) throws Exception {
        br.write("<table><tr><td><p><ul>\n");
        int index = 0;
        for(BnfItem bnfI : ng.getBnf()) {
            br.write(
                String.format("<li>   %d:  %s -> %s</li>\n",
                              index++,
                              bnfI.getReduceTo(),
                              String.join(" ", bnfI.getDefinition())));
        }
        br.write("</ul></p></td><td><p><ul>\n");
        ng.getTerms().forEach(x -> {
                try {
                    br.write(String.format("<li>%s</li>\n",x));
                } catch(Exception exc) {
                    throw new RuntimeException(exc);
                }
            });
        br.write("</ul></p></td><td><ul>\n");
        ng.getNonTerm().forEach(x -> {
                try {
                    br.write(String.format("<li>%s</li>\n",x));
                } catch(Exception exc) {
                    throw new RuntimeException(exc);
                }
            });
        br.write("</p></ul></td></tr></table>");
    }
    
    private static void printTable(BufferedWriter br, LR1Table src) throws Exception {
        Map<String, List<Trn>> table = src.getTable();
        List<String> columns = src.getOrder();
        br.write(String.format("<table><tr><th>#</th><th> %s </th></tr>\n", String.join(" </th><th> ", columns)));
        for(int off = 0; off < src.getSize(); off++) {
            final int lineIdx = off;
            List<String> line = columns.stream()
                .map(x -> {
                        Trn t = table.get(x).get(lineIdx);
                        if(null == t) {
                            return "";
                        } else {
                            return t.toDot();
                        }
                    })
                .collect(Collectors.toList());
                
            br.write(String.format("<tr><td> %d </td><td> %s </td></tr>\n",off , String.join(" </td><td> ", line)));
        }
        br.write("</table>");
      
    }

    private static void printTableCsv(BufferedWriter br, LR1Table src) throws Exception {
        Map<String, List<Trn>> table = src.getTable();
        List<String> columns = src.getOrder();
        br.write( String.join(";", columns));
        br.write("\n");
        for(int off = 0; off < src.getSize(); off++) {
            final int lineIdx = off;
            List<String> line = columns.stream()
                .map(x -> {
                        Trn t = table.get(x).get(lineIdx);
                        if(null == t) {
                            return "";
                        } else {
                            return t.toDot();
                        }
                    })
                .collect(Collectors.toList());

            br.write( String.join(";", line));
            br.write("\n");
        }
      
    }
}
