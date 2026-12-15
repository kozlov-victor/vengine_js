package com.vengine.js.ast;

import com.vengine.js.ast.generic.AbstractNode;

public interface Visitor {
    void onVisited(AbstractNode node);
}
