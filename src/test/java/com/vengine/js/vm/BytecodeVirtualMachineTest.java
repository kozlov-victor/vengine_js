package com.vengine.js.vm;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.parser.Parser;
import com.vengine.js.runtime.JsContext;
import com.vengine.js.runtime.JsNumber;
import com.vengine.js.runtime.JsString;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BytecodeVirtualMachineTest {

    @Test
    void addsNumericLiterals() {
        var result = execute("1 + 2");
        assertEquals(new JsNumber(3), result);
    }

    @Test
    void concatenatesStringAndNumber() {
        var result = execute("'value: ' + 2");
        assertEquals(new JsString("value: 2"), result);
    }

    @Test
    void addsValuesLoadedFromVariables() {
        var result = execute("var left = 2; var right = 3; left + right");
        assertEquals(new JsNumber(5), result);
    }

    @Test
    void supportsAdditionAssignment() {
        var result = execute("var value = 2; value += 3; value");
        assertEquals(new JsNumber(5), result);
    }

    @Test
    void executesIfElseWithGreaterThanAndCommaDeclarations() {
        var result = execute("var a = 1, b; if (a > 2) { b = 3; } else { b = 4; }; b");
        assertEquals(new JsNumber(4), result);
    }

    @Test
    void executesIfBranchWhenConditionIsTrue() {
        var result = execute("var a = 3, b; if (a > 2) { b = 3; } else { b = 4; }; b");
        assertEquals(new JsNumber(3), result);
    }

    @Test
    void executesElseIfBranch() {
        var result = execute("var a = 2, b; if (a > 2) { b = 3; } else if (a > 1) { b = 5; } else { b = 4; }; b");
        assertEquals(new JsNumber(5), result);
    }

    @Test
    void blockDeclarationShadowsOuterVariable() {
        var result = execute("var value = 1; { var value = 2; }; value");
        assertEquals(new JsNumber(1), result);
    }

    @Test
    void blockAssignmentUpdatesOuterVariable() {
        var result = execute("var value = 1; { value = 2; }; value");
        assertEquals(new JsNumber(2), result);
    }

    private com.vengine.js.runtime.JsValue execute(String source) {
        BytecodeGenerator generator = new BytecodeGenerator();
        BytecodeVirtualMachine vm = new BytecodeVirtualMachine();
        List<AbstractNode> nodes = new Parser(source).parse();
//        for (AbstractNode node : nodes) {
//            System.out.println(node);
//        }
        var program = generator.generate(nodes);
        program.printAsm(System.out);
        return vm.execute(program, new JsContext());
    }
}
