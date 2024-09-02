package org.rdx.lrpg;

import java.util.Map;
import java.util.HashMap;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class AnnotatedProduction {
    public static AnnotatedProduction of(String source) {
        Map<String, List<String>> ann = new HashMap<>();
        Map<String, OpPriority> pmap = new HashMap<>();
        String reduceAnnotation = null;
        List<String> prod = new ArrayList<>();
        OpPriority p = null;
        int state = 0;
        int from = 0;
        int to = 0;
        
        for(int i = 0; i < source.length(); i++) {
            char sym = source.charAt(i);
            switch(state) {
            case 0: {
                if(' ' == sym) {
                    String value = source.substring(from, i).trim();
                    if(!value.isEmpty()) { // prevent more than single space
                        prod.add(value);
                        
                        if(null != p) {
                            pmap.put(value, p); // possible to replace with int array
                            p = null;
                        }
                    }
                    from = i;
                    break;
                }
                if('`' == sym) {
                    state = 1;
                    from = i;
                }
                break;
            }
            case 1: {
                if('{' == sym) {
                    state = 2;
                } else if('+' == sym) {
                    state = 4;
                } else {
                    state = 0;
                }
                break;
            }
            case 2: {
                if('}' == sym) {
                    state = 3;
                }
                break;
            }
            case 3: {
                if('`' == sym) {
                    String ant = source.substring(from + 2, i - 1).trim();
                    if(ant.isEmpty()) {
                        Log.error("Empty translation");
                        return null;
                    }
                    if(source.length() - 1 == i) {
                        reduceAnnotation = ant;
                    } else {
                        String antBindSym = prod.get(prod.size() - 1);
                        if(!ann.containsKey(antBindSym)) {
                            ann.put(antBindSym, new ArrayList<String>());
                        }
                        ann.get(antBindSym).add(ant);
                    }
                    from = i + 1;
                }
                state = 0;
                break;
            }
            case 4: {
                if('`' == sym) {
                    if(null != p) {
                        Log.error("Incorrect priority sign place");
                        return null;
                    }
                    p = OpPriority.S;
                    state = 0;
                    from = i + 1;
                } else {
                    Log.error("Incorrect priority sign");
                    return null;
                }
                break;
            }
            }
        }
        if(from < source.length()) {
            String value = source.substring(from).trim();
            if(!value.isEmpty()) {
                prod.add(value);
                if(null != p) {
                    pmap.put(value, p); // possible to replace with int array
                    p = null;
                }
            }
        }
        if(ann.isEmpty()) {
            ann = null;
        }
        return new AnnotatedProduction(prod.toArray(new String[prod.size()]),
                                       ann,
                                       reduceAnnotation,
                                       pmap);
    }
    
    private String[] production;
    private Map<String, List<String>> annotation;
    private String reduceAnnotation;
    private Map<String, OpPriority> priority;
    
    private AnnotatedProduction(String[] production,
                                Map<String, List<String>> annotation,
                                String reduceAnnotation,
                                Map<String, OpPriority> priority) {
        this.production = production;
        this.annotation = annotation;
        this.reduceAnnotation = reduceAnnotation;
        this.priority = priority;
    }

    public String[] getProduction() {
        return this.production;
    }

    public Map<String, List<String>> getAnnotation() {
        return this.annotation;
    }

    public Map<String, OpPriority> getPriority() {
        return this.priority;
    }
    
    public String getReduceAnnotation() {
        return this.reduceAnnotation;
    }
}
