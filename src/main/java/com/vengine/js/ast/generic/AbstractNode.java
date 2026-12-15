package com.vengine.js.ast.generic;

import com.vengine.js.ast.Visitor;
import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public abstract class AbstractNode {

    @Getter protected final Token token;

    @Getter private AbstractNode parent;
    private final List<AbstractNode> children = new ArrayList<>();

    public void staticCheck(String source) {}

    protected void setChildren(AbstractNode ...children) {
        this.children.clear();
        for (AbstractNode child : children) {
            setChild(child);
        }
    }

    protected void setChildren(List<AbstractNode> list, AbstractNode ...children) {
        this.children.clear();
        for (AbstractNode child : list) {
            setChild(child);
        }
        for (AbstractNode child : children) {
            setChild(child);
        }
    }

    private void setChild(AbstractNode child) {
        this.children.add(child);
        child.parent = this;
    }

    public void visit(Visitor visitor) {
        visitor.onVisited(this);
        for (AbstractNode child : children) {
            visitor.onVisited(child);
            for (AbstractNode c : child.children) {
                c.visit(visitor);
            }
        }
    }

    public AbstractNode nextSibling() {
        var ch = parent.children.stream().toList();
        if (ch.isEmpty()) return null;
        if (this==ch.getLast()) return null;
        return ch.get(ch.indexOf(this)+1);
    }

}
