package kwee.ing2ofx.it;

import kwee.testutils.it.AbstractJarManifestIT;

public class Ing2OfxManifestIT extends AbstractJarManifestIT {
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
