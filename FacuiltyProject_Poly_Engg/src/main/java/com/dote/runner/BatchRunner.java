package com.dote.runner;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dote.config.ConfigReader;
import com.dote.driver.DriverFactory;
import com.dote.model.College;
import com.dote.model.Faculty;
import com.dote.pages.FacultyListPage;
import com.dote.pages.LoginPage;
import com.dote.utils.CollegeReader;
import com.dote.utils.ExcelWriter;
import com.google.common.io.Files;

public class BatchRunner {
	
	private static String user, pass, outDir;
    private static int timeout;

    public static void main(String[] args) throws Exception {
        user    = ConfigReader.env("LMS_USER");
        pass    = ConfigReader.env("LMS_PASS");
        timeout = ConfigReader.getInt("timeout.seconds");
        outDir  = ConfigReader.get("output.dir");
        int retries = ConfigReader.getInt("retry.count");

        List<College> colleges = CollegeReader.load(ConfigReader.get("colleges.file"));
        System.out.println("Loaded " + colleges.size() + " colleges");

        // 1. First run
        List<College> failed = runAll(colleges);

        // 2. Retry the failed ones
        for (int attempt = 1; attempt <= retries && !failed.isEmpty(); attempt++) {
            System.out.println("\n######## RETRY " + attempt + " for " + failed.size() + " failed colleges ########");
            failed = runAll(failed);
        }

        // 3. Summary + save the ones that still failed
        System.out.println("\nDone. Success: " + (colleges.size() - failed.size()) + ", Failed: " + failed.size());
        if (!failed.isEmpty()) saveFailed(failed);
    }

    private static List<College> runAll(List<College> list) {
        List<College> failed = new ArrayList<>();
        for (College college : list) {
            if (!runOne(college)) failed.add(college);
        }
        return failed;
    }

    private static boolean runOne(College college) {
        System.out.println("\n== [" + college.code() + "] " + college.name());
        WebDriver driver = DriverFactory.createChrome();   // fresh browser per college
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
            driver.get(college.url());

            new LoginPage(driver, wait).login(user, pass);

            FacultyListPage facultyPage = new FacultyListPage(driver, wait);
            facultyPage.open(ConfigReader.get("page.size"));
            List<Faculty> data = facultyPage.readAll(ConfigReader.getInt("max.completion"));

            System.out.println("-> " + data.size() + " records -> "
                    + ExcelWriter.write(data, outDir, college.safeFileName()));
            return true;
        } catch (Exception e) {
            System.out.println("-> FAILED: " + String.valueOf(e.getMessage()).split("\n")[0]);
            return false;
        } finally {
            driver.quit();
        }
    }

    private static void saveFailed(List<College> failed) throws Exception {
        Path file = Paths.get("src/main/resources/failed_colleges.csv");
    //    try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(file)))
        try (PrintWriter pw = new PrintWriter(file.toFile(), "UTF-8")) { {
            pw.println("code,name,url");
            for (College c : failed) pw.println(c.code() + "," + c.name() + "," + c.url());
        }
        System.out.println("Failed colleges saved to: " + file.toAbsolutePath());
        for (College c : failed) System.out.println("   - [" + c.code() + "] " + c.name());
    }
}
}