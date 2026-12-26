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

public class GUILayoutTest {
  private static final Logger LOGGER = MyLogger.getLogger();
  private FrameFixture frame;
  Object lock = GUILayout.lock;

  private String c_SynonymFile = "Synoniem.txt";
  private String c_IngTransFile = "Alle_rekeningen.csv";
  private String c_IngSavingTransFile = "Alle_spaarrekeningen.csv";

  private String c_SNSTransFile = "transactie-historie.xml";
  private String c_SNSTransMemoFile = "transactie-historie_memoChange.xml";
  private String c_SNSTransFileZip = "transactie-historieZip.zip";

  // private String c_IngTransEngFile = "Alle_rekeningen_eng.csv";
  // private String c_IngSavingEngTransFile = "Alle_spaarrekeningen_eng.csv";

  private UserSetting m_param = UserSetting.getInstance();
  private TestFunctions m_Functions = new TestFunctions();
  private String m_OutputDir;
  private AssertFiles m_assertFiles;

  // Expected results in following dirs:
  private String m_DirExp_Suffux = "_Exp";

  // Generated results in following dirs:
  private String m_OfxEnkelING = "OFX_ING";
  private String m_OfxEnkelINGSaving = "OFX_INGSaving";
  private String m_OfxEnkelSNS = "OFX_SNS";
  private String m_OfxEnkelMemoSNS = "OFX_SNSMemo";
  private String m_OfxCombineOneByOne = "OFX_CombineOneByOne_Syn";

  private String m_OfxEnkelSNSZip = "OFX_SNSZip";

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
   * Test handling of ING Transactions, csv to OFX.
   */
  @Test
  public void testGUILayoutING() {
    LOGGER.log(Level.INFO, "testGUILayoutING");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxEnkelING);

    frame.button("CSVXMLFile").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_IngTransFile); // Set the desired
                                                           // file name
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
          "Mies_NL54BKMG0378842587_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelING,
          "Noot_NL90KNAB0445266309_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelING,
          "Aap_NL94COBA0678011583_Alle_rekeningen.ofx");
      m_assertFiles.AssertFile(m_OfxEnkelING, "_Saldos_Alle_rekeningen.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutING");
    }
  }

  /**
   * Test handling of ING Saving transactions, csv to OFX.
   */
  @Test
  public void testGUILayoutINGSaving() {
    LOGGER.log(Level.INFO, "testGUILayoutINGSaving");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxEnkelINGSaving);

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxEnkelINGSaving));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_IngSavingTransFile); // Set the
                                                                 // desired file
                                                                 // name
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput
          .contains("Gelezen transacties: 24, na verwijdering doublures: 24"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 24"));

      m_assertFiles.AssertXmlFile(m_OfxEnkelINGSaving,
          "Aap_K222-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelINGSaving,
          "Aap_NL94COBA0678011583_K333-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelINGSaving,
          "Aap_NL94COBA0678011583_K444-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelINGSaving,
          "Mies_NL54BKMG0378842587_K111-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelINGSaving,
          "Noot_NL90KNAB0445266309_K555-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelINGSaving,
          "_Saldos_Alle_spaarrekeningen.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutINGSaving");
    }
  }

  /**
   * Test handling of SNS Transactions, CAMT0.53 to OFX.
   */
  @Test
  public void testGUILayoutSNS() {
    LOGGER.log(Level.INFO, "testGUILayoutSNS");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxEnkelSNS);

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxEnkelSNS));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_SNSTransFile); // Set the desired
                                                           // file name
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput
          .contains("Gelezen transacties: 9, na verwijdering doublures: 9"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 9"));

      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Basis_NL20LPLN0892606304_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Teun_NL38RABO0192584529_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Aap_NL45TRIO0953178943_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Vuur_NL75FVLB0105564737_transactie-historie.ofx");
      m_assertFiles.AssertFile(m_OfxEnkelSNS,
          "_Saldos_transactie-historie.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutSNS");
    }
  }

  /**
   * Test handling of SNS Transactions, CAMT0.53 to OFX.
   */
  @Test
  public void testGUILayoutSNSZip() {
    LOGGER.log(Level.INFO, "testGUILayoutSNSZip");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxEnkelSNSZip);

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxEnkelSNSZip));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_SNSTransFileZip); // Set the desired
                                                              // file name
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput
          .contains("Gelezen transacties: 9, na verwijdering doublures: 9"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 9"));

      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Basis_NL20LPLN0892606304_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Teun_NL38RABO0192584529_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Aap_NL45TRIO0953178943_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelSNS,
          "Vuur_NL75FVLB0105564737_transactie-historie.ofx");
      m_assertFiles.AssertFile(m_OfxEnkelSNS,
          "_Saldos_transactie-historie.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutSNS");
    }
  }

  /**
   * Test handling of SNS Transactions, CAMT0.53 to OFX.
   */
  @Test
  public void testGUILayoutSNSMemo() {
    LOGGER.log(Level.INFO, "testGUILayoutSNSMemo");
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxEnkelMemoSNS);

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser
        .setCurrentDirectory(new File(m_OutputDir + "/" + m_OfxEnkelMemoSNS));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_SNSTransMemoFile); // Set the
                                                               // desired file
                                                               // name
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput
          .contains("Gelezen transacties: 9, na verwijdering doublures: 9"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 9"));

      m_assertFiles.AssertXmlFile(m_OfxEnkelMemoSNS,
          "Basis_NL20LPLN0892606304_transactie-historie_memoChange.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelMemoSNS,
          "Vuur_NL75FVLB0105564737_transactie-historie_memoChange.ofx");
      m_assertFiles.AssertXmlFile(m_OfxEnkelMemoSNS,
          "Aap_NL45TRIO0953178943_transactie-historie_memoChange.ofx");
      m_assertFiles.AssertFile(m_OfxEnkelMemoSNS,
          "_Saldos_transactie-historie_memoChange.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutSNSMemo");
    }
  }

  /**
   * Test handling of Combined ING-, ING Saving- and SNS Transactions, are
   * entered one by one.
   */
  @Test
  public void testGUILayoutOneByOne() {
    LOGGER.log(Level.FINE, "testGUILayoutOneByOne");

    // Combine multiple input files
    FileUtils.checkCreateDirectory(m_OutputDir + "/" + m_OfxCombineOneByOne);

    JCheckBoxFixture checkBox = frame.checkBox("ClearTransactions");
    checkBox.uncheck();

    frame.button("OutputFolder").click();
    JFileChooserFixture fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(
        new File(m_OutputDir + "/" + m_OfxCombineOneByOne));
    fileChooser.approve();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_IngTransFile);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_IngSavingTransFile);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("CSVXMLFile").click();
    fileChooser = frame.fileChooser();
    fileChooser.setCurrentDirectory(new File(m_OutputDir));
    fileChooser.fileNameTextBox().setText(c_SNSTransFile);
    fileChooser.approve();
    frame.button("ReadTransactions").click();

    frame.button("ConvertToOFX").click();

    // Evaluate results:
    synchronized (lock) {
      String logOutput = TestLogger.getOutput();

      assertTrue(logOutput.contains(
          "Gelezen transacties: 124, na verwijdering doublures: 124"));
      assertTrue(logOutput
          .contains("Gelezen transacties: 24, na verwijdering doublures: 24"));
      assertTrue(logOutput
          .contains("Gelezen transacties: 9, na verwijdering doublures: 9"));
      assertTrue(logOutput.contains("Eindtotaal van gelezen transacties: 157"));

      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Aap_K222-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Aap_NL45TRIO0953178943_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Aap_NL94COBA0678011583_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Aap_NL94COBA0678011583_K333-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Aap_NL94COBA0678011583_K444-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Basis_NL20LPLN0892606304_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Mies_NL54BKMG0378842587_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Mies_NL54BKMG0378842587_K111-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Noot_NL90KNAB0445266309_Alle_rekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Noot_NL90KNAB0445266309_K555-12345_Alle_spaarrekeningen.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Teun_NL38RABO0192584529_transactie-historie.ofx");
      m_assertFiles.AssertXmlFile(m_OfxCombineOneByOne,
          "Vuur_NL75FVLB0105564737_transactie-historie.ofx");

      m_assertFiles.AssertFile(m_OfxCombineOneByOne,
          "_Saldos_transactie-historie.csv");

      LOGGER.log(Level.INFO, "Ready testGUILayoutCombine");
    }
  }
}
