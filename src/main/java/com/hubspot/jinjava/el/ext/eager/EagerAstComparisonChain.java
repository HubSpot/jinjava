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
package com.hubspot.jinjava.el.ext.eager;

import com.hubspot.jinjava.el.NoInvokeELContext;
import com.hubspot.jinjava.el.ext.AstComparisonChain;
import com.hubspot.jinjava.el.ext.DeferredParsingException;
import com.hubspot.jinjava.el.ext.IdentifierPreservationStrategy;
import de.odysseus.el.tree.Bindings;
import de.odysseus.el.tree.impl.ast.AstBinary;
import java.util.List;
import javax.el.ELContext;

public class EagerAstComparisonChain
  extends AstComparisonChain
  implements EvalResultHolder {

  private Object evalResult;
  private boolean hasEvalResult;

  public EagerAstComparisonChain(List<AstBinary> comparisons) {
    super(comparisons);
  }

  @Override
  public Object eval(Bindings bindings, ELContext context) {
    return EvalResultHolder.super.eval(
      () -> super.eval(bindings, context),
      bindings,
      context
    );
  }

  @Override
  public Object getEvalResult() {
    return evalResult;
  }

  @Override
  public void setEvalResult(Object evalResult) {
    this.evalResult = evalResult;
    hasEvalResult = true;
  }

  @Override
  public boolean hasEvalResult() {
    return hasEvalResult;
  }

  @Override
  public String getPartiallyResolved(
    Bindings bindings,
    ELContext context,
    DeferredParsingException deferredParsingException,
    IdentifierPreservationStrategy identifierPreservationStrategy
  ) {
    StringBuilder builder = new StringBuilder();
    for (int i = 0; i < getCardinality(); i++) {
      if (i > 0) {
        builder.append(' ').append(comparisons.get(i - 1).getOperator()).append(' ');
      }
      builder.append(
        EvalResultHolder.reconstructNode(
          bindings,
          i == 0 ? context : new NoInvokeELContext(context),
          (EvalResultHolder) getChild(i),
          deferredParsingException,
          identifierPreservationStrategy
        )
      );
    }
    return builder.toString();
  }
}
