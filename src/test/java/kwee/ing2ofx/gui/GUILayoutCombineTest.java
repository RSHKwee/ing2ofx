package kwee.ing2ofx.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFrame;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JCheckBoxFixture;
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

public class GUILayoutCombineTest {
  private static final Logger LOGGER = MyLogger.getLogger();
  private FrameFixture frame;
  Object lock = GUILayout.lock;

  private String c_SynonymFile = "Synoniem.txt";
  private String c_IngTransFile = "Alle_rekeningen.csv";
  private String c_IngSavingTransFile = "Alle_spaarrekeningen.csv";
  private String c_IngSNSAlleTrans = "SNS_ING_Alle_rekeningen.csv";

  private String c_SNSTransFile = "transactie-historie.xml";
  private String c_SNSINGAlleTrans = "SNS_ING_transactie-historie.xml";

  private UserSetting m_param = UserSetting.getInstance();
  private TestFunctions m_Functions = new TestFunctions();
  private String m_OutputDir;
  private AssertFiles m_assertFiles;

  // Expected results in following dirs:
  private String m_DirExp_Suffux = "_Exp";

  // Generated results in following dirs:
  private String m_OfxCombine = "OFX_Combine";
  private String m_OfxCombineSyn = "OFX_Combine_Syn";
  private String m_OfxCombineDouble = "OFX_CombineDouble_Syn";
  private String m_OfxCombineSimple = "OFX_CombineSimple";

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

//    m_param.set_AcountSeparateOFX(true);
    m_param.set_ConvertDecimalSeparator(false);
    m_param.set_ConvertDateFormat(false);
    m_param.set_SeparatorComma(false);
    m_param.set_Java(true);
    m_param.set_Level(Level.INFO);
    m_param.set_Language("nl");

    File ll_file = m_Functions.GetResourceFile(c_SynonymFile);
    m_OutputDir = ll_file.getParent();
    m_param.set_Synonym_file(new File(m_OutputDir + "/" + c_SynonymFile));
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
   * Test handling of Combined ING-, ING Saving- and SNS Transactions.
   */
  @Test
  public void testGUILayoutCombine() {
    LOGGER.log(Level.INFO, "testGUILayoutCombine");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxCombine);

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxCombine));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));

    // Select multiple files
    File file1 = new File(m_OutputDir + "/" + c_IngTransFile);
    File file2 = new File(m_OutputDir + "/" + c_IngSavingTransFile);
    File file3 = new File(m_OutputDir + "/" + c_SNSTransFile);
    fileChooser.selectFiles(file1, file2, file3);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput.contains(
          "Gelezen transacties: 157, na verwijdering doublures: 157"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 157"));

      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Aap_K222-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Aap_NL45TRIO0953178943_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Aap_NL94COBA0678011583_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Aap_NL94COBA0678011583_K333-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Aap_NL94COBA0678011583_K444-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Basis_NL20LPLN0892606304_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Mies_NL54BKMG0378842587_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Mies_NL54BKMG0378842587_K111-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Noot_NL90KNAB0445266309_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Noot_NL90KNAB0445266309_K555-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Teun_NL38RABO0192584529_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombine,
          "Vuur_NL75FVLB0105564737_transactie-historie.ofx");
      m_assertFiles.AssertFile(m_OfxCombine, "_Saldos_transactie-historie.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutCombine");
    }
  }

  /**
   * Test handling of Combined ING-, ING Saving- and SNS Transactions and make
   * use of a Synonym file.
   */
  @Test
  public void testGUILayoutCombineSyn() {
    LOGGER.log(Level.INFO, "testGUILayoutCombineSyn");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxCombineSyn);

    // Define Synonym file
    frame.menuItem("SynonymFile").click();
    JFileChooserFixture fileChoosersyn = frame.fileChooser();
    fileChoosersyn.setCurrentDirectory(new File(m_OutputDir));
    fileChoosersyn.fileNameTextBox().setText(c_SynonymFile);
    fileChoosersyn.approve();

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxCombineSyn));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));

    // Select multiple files
    File file1 = new File(m_OutputDir + "/" + c_IngTransFile);
    File file2 = new File(m_OutputDir + "/" + c_IngSavingTransFile);
    File file3 = new File(m_OutputDir + "/" + c_SNSTransFile);
    fileChooser.selectFiles(file1, file2, file3);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput.contains(
          "Gelezen transacties: 157, na verwijdering doublures: 157"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 157"));

      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Aap_K222-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Aap_NL45TRIO0953178943_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Aap_NL94COBA0678011583_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Aap_NL94COBA0678011583_K333-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Aap_NL94COBA0678011583_K444-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Basis_NL20LPLN0892606304_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Mies_NL54BKMG0378842587_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Mies_NL54BKMG0378842587_K111-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Noot_NL90KNAB0445266309_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Noot_NL90KNAB0445266309_K555-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Teun_NL38RABO0192584529_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSyn,
          "Vuur_NL75FVLB0105564737_transactie-historie.ofx");
      m_assertFiles.AssertFile(m_OfxCombineSyn,
          "_Saldos_transactie-historie.csv");
      LOGGER.log(Level.INFO, "Ready testGUILayoutCombineSyn");
    }
  }

  /**
   * Test double transactions, doubles are filtered.
   */
  @Test
  public void testGUILayoutDouble() {
    LOGGER.log(Level.INFO, "testGUILayoutDouble");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxCombineDouble);

    JCheckBoxFixture checkBox = frame.checkBox("ClearTransactions");
    checkBox.uncheck();

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxCombineDouble));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    // Select multiple files
    File file1 = new File(m_OutputDir + "/" + c_IngTransFile);
    File file2 = new File(m_OutputDir + "/" + c_IngSavingTransFile);
    File file3 = new File(m_OutputDir + "/" + c_SNSTransFile);
    fileChooser.selectFiles(file1, file2, file3);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    LOGGER.log(Level.INFO, "Read again (double).....");
    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));

    file1 = new File(m_OutputDir + "/" + c_IngTransFile);
    file2 = new File(m_OutputDir + "/" + c_IngSavingTransFile);
    file3 = new File(m_OutputDir + "/" + c_SNSTransFile);
    fileChooser.selectFiles(file1, file2, file3);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      // Logmessages
      String logOutput = TestLogger.getOutput();
      assertTrue(logOutput.contains(
          "Gelezen transacties: 157, na verwijdering doublures: 157"));
      assertTrue(logOutput
          .contains("Gelezen transacties: 157, na verwijdering doublures: 0"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 157"));

      // Generated files
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Aap_K222-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Aap_NL45TRIO0953178943_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Aap_NL94COBA0678011583_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Aap_NL94COBA0678011583_K333-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Aap_NL94COBA0678011583_K444-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Basis_NL20LPLN0892606304_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Mies_NL54BKMG0378842587_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Mies_NL54BKMG0378842587_K111-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Noot_NL90KNAB0445266309_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Noot_NL90KNAB0445266309_K555-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Teun_NL38RABO0192584529_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineDouble,
          "Vuur_NL75FVLB0105564737_transactie-historie.ofx");
      m_assertFiles.AssertFile(m_OfxCombineDouble,
          "_Saldos_transactie-historie.csv");
      LOGGER.log(Level.INFO, "Ready testGUILayoutCombine");
    }
  }

  @Test
  public void testGUILayoutSimple() {
    LOGGER.log(Level.INFO, "testGUILayoutSimple");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxCombineSimple);

    JCheckBoxFixture checkBox = frame.checkBox("ClearTransactions");
    checkBox.uncheck();

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxCombineSimple));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    // Select multiple files
    File file1 = new File(m_OutputDir + "/" + c_IngSNSAlleTrans);
    File file2 = new File(m_OutputDir + "/" + c_SNSINGAlleTrans);

    fileChooser.selectFiles(file1, file2);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      // Logmessages
      String logOutput = TestLogger.getOutput();
      assertTrue(logOutput
          .contains("Gelezen transacties: 4, na verwijdering doublures: 4"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 4"));

      // Generated files
      m_assertFiles.AssertXmlFile(m_OfxCombineSimple,
          "Aap_NL94COBA0678011583_SNS_ING_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineSimple,
          "Basis_NL20LPLN0892606304_SNS_ING_transactie-historie.ofx");
      m_assertFiles.AssertFile(m_OfxCombineSimple,
          "_Saldos_SNS_ING_transactie-historie.csv");
      LOGGER.log(Level.INFO, "Ready testGUILayoutSimple");
    }
  }
}
