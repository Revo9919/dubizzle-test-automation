# Dubizzle test automation

Browser tests for three journeys on [dubizzle.com.eg](https://www.dubizzle.com.eg/en/), written for a software quality assurance course. The same journeys are automated with three tools, to compare them.

| Journey | What is checked |
| --- | --- |
| Filter and save | Filter properties by "Rent", open the first result, check that it is a rental and add it to the favourites |
| Remove from favourites | Open the favourites, remove the first property and check that it is gone |
| Quick apply | Open the jobs section, fill in the application form and send it |

| Folder | Tool |
| --- | --- |
| `testng` | Selenium WebDriver with TestNG, three browsers at the same time, and a listener that prints the results |
| `cucumber` | Selenium WebDriver with Cucumber feature files |
| `selenium-ide` | A recording for the Selenium IDE browser extension |

## Run them

You need Java 17 or newer, Maven and Chrome. Selenium downloads the matching ChromeDriver by itself.

Set the test account first. In PowerShell:

```powershell
$env:DUBIZZLE_EMAIL = "your test account"
$env:DUBIZZLE_PASSWORD = "its password"
```

Then, in `testng` or `cucumber`:

```
mvn test
```

For Selenium IDE, open `selenium-ide/dubizzle.side` and replace `${email}` and `${password}` with the test account.

## Before you run them

- The tests use the real website, and "Quick apply" would send a real application to a real employer. The TestNG and Cucumber versions therefore skip that last step unless you set `DUBIZZLE_SUBMIT_APPLICATION` to `true`. The Selenium IDE recording has no such check, so leave out its `quickApply` test.
- Set `DUBIZZLE_PHONE` if the form should use a specific phone number.
- "Remove from favourites" is skipped when the favourites are empty.
- The tests find elements by class names that dubizzle generates, such as `_948d9e0a`. They were written in May 2025 and will need new locators after the site changes.
