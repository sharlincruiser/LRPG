package test;

import java.util.List;

public interface Syn {
    boolean parse(Lex lex);
    boolean compile(Lex lex);
    List<String> getMessages();
    void addMessage(String msg);
}
