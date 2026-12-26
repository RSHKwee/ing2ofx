package kwee.ing2ofx.it;

import kwee.testutils.it.AbstractIT;

public class Ing2OfxIT extends AbstractIT {
  private String c_MainClass = "kwee.ing2ofx.main.Main";
  private String c_MainClassPath = "kwee/ing2ofx/main/Main.class";

  @Override
  protected String mainClassName() {
    return c_MainClass;
  }

  @Override
  protected String mainClassPath() {
    return c_MainClassPath;
  }
}
