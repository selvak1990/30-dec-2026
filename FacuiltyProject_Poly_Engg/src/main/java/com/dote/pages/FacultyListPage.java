package com.dote.pages;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dote.model.Faculty;

public class FacultyListPage {
	private final WebDriver driver;
    private final WebDriverWait wait;

    // ---------- Locators ----------
    private final By facultyIcon   = By.xpath("(//div[@class='caption ng-binding'])[2]");
    private final By facultyTab    = By.cssSelector("a[data-ui-sref='faculties']");
    private final By clearBtn      = By.xpath("//button[@class='btn btn-primary btn-sm']");
    private final By listViewBtn   = By.xpath("//*[normalize-space()='List View']");
    private final By pageSizeDrop  = By.cssSelector("select[ng-model='paginationOptions.lengthPerPage']");
    private final By tableRows     = By.cssSelector("table tbody tr");
    private final By firstRowId    = By.cssSelector("table tbody tr td:nth-child(2)");
    private final By totalRecords  = By.xpath("//*[contains(text(),'Total Records')]");

    private By pageButton(int n) {
        return By.xpath("//button[contains(@ng-click,'fetchData') and normalize-space()='" + n + "']");
    }

    public FacultyListPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    // ---------- Open Faculty List and set page size ----------
    public void open(String pageSize) {
        wait.until(ExpectedConditions.elementToBeClickable(facultyIcon)).click();
        wait.until(ExpectedConditions.elementToBeClickable(facultyTab)).click();
        wait.until(ExpectedConditions.elementToBeClickable(clearBtn)).click();
        wait.until(ExpectedConditions.elementToBeClickable(listViewBtn)).click();
        new Select(wait.until(ExpectedConditions.elementToBeClickable(pageSizeDrop)))
                .selectByVisibleText(pageSize);
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
    }

    // ---------- Read all pages ----------
    public List<Faculty> readAll(int maxCompletion) {
        List<Faculty> result = new ArrayList<>();

        int total = getTotalRecords();
        int pageSize = Integer.parseInt(new Select(driver.findElement(pageSizeDrop))
                .getFirstSelectedOption().getText().trim());
        int pages = (int) Math.ceil((double) total / pageSize);
        System.out.println("Total records: " + total + " | Page size: " + pageSize + " | Pages: " + pages);

        for (int page = 1; page <= pages; page++) {
            if (page > 1) goToPage(page);

            List<WebElement> rows = wait.until(
                    ExpectedConditions.visibilityOfAllElementsLocatedBy(tableRows));

            for (WebElement row : rows) {
                List<WebElement> c = row.findElements(By.tagName("td"));
                if (c.size() < 11) continue;

                String completion = c.get(10).getText().trim();
                String digits = completion.replaceAll("[^0-9]", "");
                if (digits.isEmpty() || Integer.parseInt(digits) > maxCompletion) continue;

                result.add(new Faculty(
                        c.get(1).getText().trim(),   // Faculty Id
                        c.get(2).getText().trim(),   // Name
                        c.get(5).getText().trim(),   // Department
                        completion,                  // Profile Completion %
                        c.get(8).getText().trim(),   // Status
                        c.get(9).getText().trim())); // Status Type
            }
            System.out.println("Scraped page " + page + " | Cumulative records: " + result.size());
        }
        return result;
    }

    // ---------- Helpers ----------
    private int getTotalRecords() {
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(totalRecords)).getText();
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));   // "Total Records : 310" -> 310
    }

    private void goToPage(int n) {
        String firstIdBefore = driver.findElement(firstRowId).getText();

        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(pageButton(n)));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", btn);

        // wait until the page button is active AND the table shows new data
        wait.until(d -> {
            try {
                String cls = d.findElement(pageButton(n)).getAttribute("class");
                String firstIdNow = d.findElement(firstRowId).getText();
                return cls != null && cls.contains("active") && !firstIdNow.equals(firstIdBefore);
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
    }
}