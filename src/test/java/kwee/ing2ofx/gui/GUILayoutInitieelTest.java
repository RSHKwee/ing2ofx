package kwee.ing2ofx.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFrame;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JFileChooserFixture;
import org.assertj.swing.launcher.ApplicationLauncher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import kwee.ing2ofx.main.UserSetting;
import kwee.library.FileUtils;
import kwee.logger.MyLogger;
import kwee.logger.TestLogger;
import kwee.testutils.TestFunctions;
import kwee.testutils.asserts.AssertFiles;

public class GUILayoutInitieelTest {
  private static final Logger LOGGER = MyLogger.getLogger();
  private FrameFixture frame;
  Object lock = GUILayout.lock;

  private String c_SynonymFile = "Synoniem.txt";
  private String c_IngTransFile = "Alle_rekeningen.csv";

  private UserSetting m_param = UserSetting.getInstance();
  private TestFunctions m_Functions = new TestFunctions();
  private String m_OutputDir = "";
  private AssertFiles m_assertFiles;

  // Expected results in following dirs:
  private String m_DirExp_Suffux = "_Exp";

  // Generated results in following dirs:
  private String m_OfxEnkelING = "OFX_ING_Init";

  /**
   * setUp, store original User parameters and reset parameters for Test
   * purpose. Start GUI
   */
  @BeforeEach
  public void setUp() throws Exception {
    m_param = UserSetting.getInstance();

    // Parameters
    m_param.freeze();
    m_param.set_ClearTransactions(true);

    m_param.set_ConvertDecimalSeparator(false);
    m_param.set_ConvertDateFormat(false);
    m_param.set_SeparatorComma(false);
    m_param.set_Java(true);
    m_param.set_Level(Level.INFO);
    m_param.set_Language("nl");

    // Used for determination Output directory
    // And afterwards clean Synonyms
    File ll_file = m_Functions.GetResourceFile(c_SynonymFile);
    m_OutputDir = ll_file.getParent();
    m_param.remove_Synonym_file();

    m_param.save();
    m_assertFiles = new AssertFiles(m_OutputDir, m_DirExp_Suffux);

    // Start de applicatie via ApplicationLauncher (deze roept createAndShowGUI
    // zelf aan op de EDT). Niet daarna nog eens createAndShowGUI() aanroepen.
    ApplicationLauncher.application(kwee.ing2ofx.main.Main.class).start();

    // Robot en fixture ophalen; waitForIdle synchroniseert met de EDT
    // in plaats van een blinde sleep.
    Robot robot = BasicRobot.robotWithCurrentAwtHierarchy();
    robot.waitForIdle();

    // Haal het frame op dat door de applicatie is aangemaakt.
    JFrame l_frame = robot.finder().find(
        new org.assertj.swing.core.GenericTypeMatcher<JFrame>(JFrame.class) {
          @Override
          protected boolean isMatching(JFrame frame) {
            return frame.isShowing();
          }
        });

    frame = new FrameFixture(robot, l_frame);
    frame.robot().waitForIdle();

    TestLogger.setup(Level.INFO);
  }

  /**
   * Reset User parameters to original settings. Close GUI.
   */
  @AfterEach
  public void tearDown() throws Exception {
    m_param.unfreeze();
    m_param.save();
    if (this.frame != null) {
      this.frame.cleanUp();
    }
    TestLogger.close();
  }

  /**
   * Test handling of ING Transactions, csv to OFX. Test initial installation on
   * clean system.
   */
  @Test
  public void testGUIInitieelLayoutING() {
    LOGGER.log(Level.INFO, "testGUIInitieelLayoutING");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxEnkelING);

    frame.button("CSVXMLFile").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_IngTransFile);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("OutputFolder").click();
    fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxEnkelING + "/"));
    fileChooser.approve();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput.contains(
          "Gelezen transacties: 124, na verwijdering doublures: 124"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 124"));

      m_assertFiles.AssertXmlFile(m_OfxEnkelING,
          "NL54BKMG0378842587_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelING,
          "NL90KNAB0445266309_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelING,
          "NL94COBA0678011583_Alle_rekeningen.ofx");
      m_assertFiles.AssertFile(m_OfxEnkelING, "_Saldos_Alle_rekeningen.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutING");
    }
  }
}