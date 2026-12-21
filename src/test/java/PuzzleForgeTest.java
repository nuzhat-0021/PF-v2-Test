import java.time.Duration;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PuzzleForgeTest {

    WebDriver driver;
    WebDriverWait wait;
    String url = "https://puzzleforge-v2.vercel.app/";

    // Runs ONCE before all tests: open Chrome and go to the site
    @BeforeClass
    public void openBrowser() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(url);
    }

    // Runs ONCE after all tests: close Chrome
    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Small pause so you can watch what happens (you can delete or shorten this)
    void pause() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Helper: closes any open dashboard modal and waits for its exit animation to finish
    void closeActiveModal() {
        WebElement closeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.fixed.inset-0.z-50 button.absolute.top-5.right-5")));
        closeBtn.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.fixed.inset-0.z-50")));
    }

    // 1. Verify page title on landing screen
    @Test(priority = 1)
    public void checkTitle() {
        Assert.assertEquals(driver.getTitle(), "puzzleforge_v2");
        pause();
    }

    // 2. Verify landing page renders content and headings
    @Test(priority = 2)
    public void checkPageIsNotBlank() {
        wait.until(d -> d.findElements(By.cssSelector("button, a, canvas, input, img")).size() > 0
                || !d.findElement(By.tagName("body")).getText().trim().isEmpty());
        WebElement puzzleHeading = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[normalize-space()='PUZZLE']")));
        WebElement forgeHeading = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[normalize-space()='FORGE']")));
        Assert.assertTrue(puzzleHeading.isDisplayed(), "PUZZLE heading should be visible");
        Assert.assertTrue(forgeHeading.isDisplayed(), "FORGE heading should be visible");
        pause();
    }

    // 3. Verify buttons exist on landing screen (including PLAY)
    @Test(priority = 3)
    public void checkButtonsExist() {
        WebElement playBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='PLAY']")));
        List<WebElement> buttons = driver.findElements(By.tagName("button"));
        System.out.println("Buttons found: " + buttons.size());
        for (WebElement b : buttons) {
            System.out.println("  button text: '" + b.getText() + "'");
        }
        Assert.assertTrue(buttons.size() > 0, "No buttons found on the page");
        Assert.assertTrue(playBtn.isDisplayed() && playBtn.isEnabled(), "PLAY button should be enabled");
    }

    // 4. Click PLAY button and verify transition to main dashboard
    @Test(priority = 4)
    public void clickFirstButton() {
        WebElement playBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='PLAY']")));
        playBtn.click();

        WebElement playerBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[.//span[normalize-space()='PLAYER']]")));
        WebElement creatorBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[.//span[normalize-space()='CREATOR']]")));

        Assert.assertTrue(playerBtn.isDisplayed(), "PLAYER button should appear after clicking PLAY");
        Assert.assertTrue(creatorBtn.isDisplayed(), "CREATOR button should appear after clicking PLAY");
        Assert.assertTrue(driver.getCurrentUrl().contains("puzzleforge-v2.vercel.app"));
        pause();
    }

    // 5. Verify 3.5s Onboarding Story card appears and complete the 4-step Guided Tour
    @Test(priority = 5)
    public void testOnboardingStoryAndGuidedTour() {
        WebElement storyHeading = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h2[contains(normalize-space(),'What is PuzzleForge?')]")));
        Assert.assertTrue(storyHeading.isDisplayed(), "Story card should appear for first-time visitors");

        WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='CONTINUE TO EXPLORE']]")));
        continueBtn.click();

        // Wait for story card exit animation to finish before clicking tour steps
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//h2[contains(normalize-space(),'What is PuzzleForge?')]")));

        // Step 1 -> Step 2 -> Step 3 -> Step 4
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(.,'Configure game settings')]")));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'NEXT')]"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(.,'Track your unlocked trophies')]")));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'NEXT')]"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(.,'Enter Player Mode')]")));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'NEXT')]"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[contains(.,'Enter Creator Studio')]")));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='FINISH TOUR']"))).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//button[normalize-space()='FINISH TOUR']")));
        pause();
    }

    // 6. Test Achievements modal opens and displays badges
    @Test(priority = 6)
    public void testAchievementsModal() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[title='Achievements']"))).click();

        WebElement modalTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(normalize-space(),'Trophies & Badges')]")));
        WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[normalize-space()='First Escape']")));

        Assert.assertTrue(modalTitle.isDisplayed());
        Assert.assertTrue(badge.isDisplayed());
        pause();
        closeActiveModal();
    }

    // 7. Test Global Leaderboard modal opens and shows ranked rows
    @Test(priority = 7)
    public void testLeaderboardModal() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[title='Leaderboard']"))).click();

        WebElement modalTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(normalize-space(),'Global Leaderboard')]")));
        List<WebElement> rows = driver.findElements(By.xpath("//table//tbody/tr"));

        Assert.assertTrue(modalTitle.isDisplayed());
        Assert.assertTrue(rows.size() >= 3, "Leaderboard should show at least 3 ranked players");
        pause();
        closeActiveModal();
    }

    // 8. Test Settings modal opens and Master Audio toggle switches ON <-> OFF
    @Test(priority = 8)
    public void testSettingsAudioToggle() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[title='Settings']"))).click();

        WebElement modalTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(normalize-space(),'Audio & Controls')]")));
        Assert.assertTrue(modalTitle.isDisplayed());

        WebElement toggleBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[normalize-space()='Master Audio']/following-sibling::button")));
        Assert.assertEquals(toggleBtn.getText().trim(), "ON");

        toggleBtn.click();
        Assert.assertEquals(toggleBtn.getText().trim(), "OFF");

        toggleBtn.click();
        Assert.assertEquals(toggleBtn.getText().trim(), "ON");
        pause();
        closeActiveModal();
    }

    // 9. Test Login modal -> Play as Guest -> Profile badge -> Log Out
    @Test(priority = 9)
    public void testGuestLoginAndLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[title='Login / Signup']"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(normalize-space(),'Account Portal')]")));

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='Play as Guest']]"))).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.fixed.inset-0.z-50")));

        WebElement profileBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[title='My Account Profile']")));
        Assert.assertTrue(profileBtn.getText().toUpperCase().contains("GUEST"),
                "Navbar profile pill should show GUEST badge");
        pause();

        profileBtn.click();
        WebElement guestLabel = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(normalize-space(),'Guest Adventurer')]")));
        Assert.assertTrue(guestLabel.isDisplayed());

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'Log Out')]"))).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.fixed.inset-0.z-50")));
        WebElement loginBtnAgain = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("button[title='Login / Signup']")));
        Assert.assertTrue(loginBtnAgain.isDisplayed(), "Login button should reappear after logout");
        pause();
    }

    // 10. Test PLAYER button can be clicked and Room Code input toggles properly
    @Test(priority = 10)
    public void testPlayerButtonCanBeClicked() {
        WebElement playerBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='PLAYER']]")));
        Assert.assertTrue(playerBtn.isEnabled(), "PLAYER button should be enabled");
        playerBtn.click();

        WebElement modalTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(normalize-space(),'Player Mode')]")));
        WebElement communityOpt = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[normalize-space()='Play Community Room']")));
        WebElement codeOpt = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[.//span[normalize-space()='Enter Room Code']]")));

        Assert.assertTrue(modalTitle.isDisplayed());
        Assert.assertTrue(communityOpt.isDisplayed());

        codeOpt.click();
        WebElement codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='e.g. FORGE-892']")));
        Assert.assertTrue(codeInput.isDisplayed(), "Room code input should appear");
        pause();
        closeActiveModal();
    }

    // 11. Test joining the built-in FORGE-DEMO room in 3D Player Escape View and exiting back
    @Test(priority = 11)
    public void testJoinDemoRoomAndExitToHub() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='PLAYER']]"))).click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[.//span[normalize-space()='Enter Room Code']]"))).click();

        WebElement codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='e.g. FORGE-892']")));
        codeInput.clear();
        codeInput.sendKeys("FORGE-DEMO");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='[ Play ]']"))).click();

        WebElement exitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='Exit to Hub']]")));
        WebElement roomBadge = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[normalize-space()='FORGE-DEMO']")));
        WebElement inventoryLabel = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(.,'Inventory:')]")));

        Assert.assertTrue(exitBtn.isDisplayed());
        Assert.assertTrue(roomBadge.isDisplayed());
        Assert.assertTrue(inventoryLabel.isDisplayed());
        pause();

        exitBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[.//span[normalize-space()='CREATOR']]")));
    }

    // 12. Test CREATOR button can be clicked and shows all 4 room templates
    @Test(priority = 12)
    public void testCreatorButtonCanBeClicked() {
        WebElement creatorBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='CREATOR']]")));
        Assert.assertTrue(creatorBtn.isEnabled(), "CREATOR button should be enabled");
        creatorBtn.click();

        WebElement header = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h2[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'SELECT ROOM TEMPLATE')]")));
        Assert.assertTrue(header.isDisplayed());

        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[normalize-space()='Dungeon Vault']"))).isDisplayed());
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[normalize-space()='Abandoned Office']"))).isDisplayed());
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[normalize-space()='Sci-Fi Laboratory']"))).isDisplayed());
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[normalize-space()='Creepy Asylum']"))).isDisplayed());

        WebElement forgeBtn = driver.findElement(
                By.xpath("//button[.//span[normalize-space()='FORGE THIS ROOM']]"));
        Assert.assertFalse(forgeBtn.isEnabled(), "FORGE THIS ROOM should be disabled before selecting a template");
        pause();
    }

    // 13. Test selecting Abandoned Office and clicking FORGE THIS ROOM triggers the Coming Soon alert popup
    @Test(priority = 13)
    public void testAbandonedOfficePopup() {
        if (driver.findElements(By.xpath("//h3[normalize-space()='Abandoned Office']")).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[.//span[normalize-space()='CREATOR']]"))).click();
        }

        WebElement officeCard = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'cursor-pointer') and .//h3[normalize-space()='Abandoned Office']]")));
        officeCard.click();

        WebElement forgeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='FORGE THIS ROOM']]")));
        Assert.assertTrue(forgeBtn.isEnabled(), "FORGE THIS ROOM should enable after selecting Abandoned Office");
        forgeBtn.click();

        Alert popup = wait.until(ExpectedConditions.alertIsPresent());
        String popupText = popup.getText();
        System.out.println("Abandoned Office popup text: " + popupText);

        Assert.assertTrue(popupText.contains("Abandoned Office"), "Popup should mention Abandoned Office");
        Assert.assertTrue(popupText.contains("under construction"), "Popup should mention under construction");
        pause();
        popup.accept();
    }

    // 14. Test selecting Dungeon Vault opens the 3D Editor and navigates back to Dashboard
    @Test(priority = 14)
    public void testOpenDungeonVaultEditorAndBack() {
        WebElement dungeonCard = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'cursor-pointer') and .//h3[normalize-space()='Dungeon Vault']]")));
        dungeonCard.click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='FORGE THIS ROOM']]"))).click();

        WebElement editorTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[normalize-space()='Dungeon Vault']")));
        WebElement catalogTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(translate(normalize-space(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'VAULT CATALOG')]")));
        WebElement publishBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[.//span[normalize-space()='Publish']]")));

        Assert.assertTrue(editorTitle.isDisplayed());
        Assert.assertTrue(catalogTitle.isDisplayed());
        Assert.assertTrue(publishBtn.isDisplayed());
        pause();

        // Back from 3D Editor -> Creator Board
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[title='Return to Dashboard']"))).click();

        // Back from Creator Board -> Main Dashboard
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='BACK TO DASHBOARD']]"))).click();

        WebElement playerBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[.//span[normalize-space()='PLAYER']]")));
        Assert.assertTrue(playerBtn.isDisplayed(), "Should return to main dashboard");
        pause();
    }

    // 15. Verify browser refresh reloads cleanly
    @Test(priority = 15)
    public void checkRefreshWorks() {
        driver.navigate().refresh();
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
        Assert.assertEquals(driver.getTitle(), "puzzleforge_v2");
        WebElement playBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='PLAY']")));
        Assert.assertTrue(playBtn.isDisplayed());
        pause();
    }

    // 16. Verify responsive mobile viewport does not overflow horizontally
    @Test(priority = 16)
    public void checkMobileView() {
        driver.manage().window().setSize(new Dimension(390, 844));
        pause();
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Long scrollWidth = (Long) js.executeScript("return document.documentElement.scrollWidth");
        Long clientWidth = (Long) js.executeScript("return document.documentElement.clientWidth");
        Assert.assertTrue(scrollWidth <= clientWidth + 1, "Page scrolls sideways on mobile");
    }
}