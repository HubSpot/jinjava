/**
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hubspot.jinjava.el.ext;

import de.odysseus.el.tree.Bindings;
import de.odysseus.el.tree.impl.ast.AstBinary;
import de.odysseus.el.tree.impl.ast.AstLiteral;
import de.odysseus.el.tree.impl.ast.AstNode;
import de.odysseus.el.tree.impl.ast.AstRightValue;
import java.util.List;
import javax.el.ELContext;

public class AstComparisonChain extends AstRightValue {

  protected final List<AstBinary> comparisons;

  public AstComparisonChain(List<AstBinary> comparisons) {
    this.comparisons = List.copyOf(comparisons);
  }

  @Override
  public Object eval(Bindings bindings, ELContext context) {
    Object left = getChild(0).eval(bindings, context);
    for (int i = 0; i < comparisons.size(); i++) {
      Object right = getChild(i + 1).eval(bindings, context);
      Object result = comparisons
        .get(i)
        .getOperator()
        .eval(bindings, context, new EvaluatedValue(left), new EvaluatedValue(right));
      if (!bindings.convert(result, Boolean.class)) {
        return Boolean.FALSE;
      }
      left = right;
    }
    return Boolean.TRUE;
  }

  @Override
  public void appendStructure(StringBuilder builder, Bindings bindings) {
    getChild(0).appendStructure(builder, bindings);
    for (int i = 0; i < comparisons.size(); i++) {
      builder.append(' ').append(comparisons.get(i).getOperator()).append(' ');
      getChild(i + 1).appendStructure(builder, bindings);
    }
  }

  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder(getChild(0).toString());
    for (int i = 0; i < comparisons.size(); i++) {
      builder.append(' ').append(comparisons.get(i).getOperator()).append(' ');
      builder.append(getChild(i + 1));
    }
    return builder.toString();
  }

  @Override
  public int getCardinality() {
    return comparisons.size() + 1;
  }

  @Override
  public AstNode getChild(int i) {
    if (i == 0) {
      return comparisons.get(0).getChild(0);
    }
    return i > 0 && i <= comparisons.size() ? comparisons.get(i - 1).getChild(1) : null;
  }

  private static class EvaluatedValue extends AstLiteral {

    private final Object value;

    private EvaluatedValue(Object value) {
      this.value = value;
    }

    @Override
    public Object eval(Bindings bindings, ELContext context) {
      return value;
    }

    @Override
    public void appendStructure(StringBuilder builder, Bindings bindings) {
      builder.append(value);
    }
  }
}
