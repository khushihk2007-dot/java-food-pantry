const { test, expect } = require("@playwright/test");

// Helper returning a local YYYY-MM-DD date string offset by days from today
function getDateOffset(daysOffset) {
  const date = new Date();
  date.setDate(date.getDate() + daysOffset);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

// Helper to attach console, pageerror, and failed network listeners to a page
function attachErrorTrackers(page) {
  const errors = [];
  page.on("console", (msg) => {
    if (msg.type() === "error") {
      errors.push(`Console error: ${msg.text()}`);
    }
  });
  page.on("pageerror", (err) => {
    errors.push(`Page error: ${err.message}`);
  });
  page.on("response", (res) => {
    if (res.status() >= 400) {
      errors.push(`HTTP ${res.status()} on ${res.url()}`);
    }
  });
  return errors;
}

// Helper to add a pantry item via the My Pantry UI form
async function addPantryItem(page, { name, category, quantity, unit, purchaseDate, expiryDate }) {
  await page.click("#openAddFormBtn");
  await expect(page.locator("#pantryFormCard")).toBeVisible();
  await page.fill("#itemName", name);
  await page.selectOption("#itemCategory", category);
  await page.fill("#itemQuantity", String(quantity));
  await page.selectOption("#itemUnit", unit);
  await page.fill("#itemPurchaseDate", purchaseDate);
  await page.fill("#itemExpiry", expiryDate);
  await page.click("#formSubmitBtn");
}

test.describe("Smart Pantry Frontend End-to-End Test Suite", () => {
  test("1. Sidebar navigation switches all 6 pages without errors or reloads", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");

    const sections = [
      { key: "dashboard", title: "Dashboard" },
      { key: "pantry", title: "My Pantry" },
      { key: "expiry", title: "Expiry Tracker" },
      { key: "use-first", title: "Use First" },
      { key: "recipes", title: "Recipe Suggestions" },
      { key: "shopping", title: "Shopping List" }
    ];

    for (const sec of sections) {
      const navBtn = page.locator(`.nav-link[data-section="${sec.key}"]`);
      await navBtn.click();
      await expect(navBtn).toHaveClass(/active/);
      await expect(page.locator(`#section-${sec.key}`)).toHaveClass(/active/);
      await expect(page.locator("#pageTitle")).toHaveText(sec.title);
    }

    expect(errors).toEqual([]);
  });

  test("2. Dashboard displays welcome, summary cards, panels, and working quick actions", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");

    // Welcome text
    await expect(page.locator("#section-dashboard .welcome-title")).toHaveText("Welcome to Smart Pantry");
    await expect(page.locator("#section-dashboard .welcome-desc")).toHaveText("Manage your food, track expiry dates and reduce waste.");

    // Preview panels render items
    await expect(page.locator("#dashboardRecentList .mini-list-item")).toHaveCount(4);
    await expect(page.locator("#dashboardUseFirstList .mini-list-item")).toHaveCount(4);

    // Four summary cards with initial sample counts (8 total: 3 fresh, 4 expiring, 1 expired)
    await expect(page.locator("#statTotal")).toHaveText("8");
    await expect(page.locator("#statFresh")).toHaveText("3");
    await expect(page.locator("#statExpiring")).toHaveText("4");
    await expect(page.locator("#statExpired")).toHaveText("1");

    // Quick Action: + Add Pantry Item -> opens My Pantry + Add form
    await page.click('.quick-actions-buttons button[data-goto="pantry"]');
    await expect(page.locator("#section-pantry")).toHaveClass(/active/);
    await expect(page.locator('.nav-link[data-section="pantry"]')).toHaveClass(/active/);
    await expect(page.locator("#pantryFormCard")).toBeVisible();

    // Quick Action: View Expiring Items -> opens Expiry Tracker
    await page.click('.nav-link[data-section="dashboard"]');
    await page.click('.quick-actions-buttons button[data-goto="expiry"]');
    await expect(page.locator("#section-expiry")).toHaveClass(/active/);
    await expect(page.locator('.nav-link[data-section="expiry"]')).toHaveClass(/active/);

    // Quick Action: View Shopping List -> opens Shopping List
    await page.click('.nav-link[data-section="dashboard"]');
    await page.click('.quick-actions-buttons button[data-goto="shopping"]');
    await expect(page.locator("#section-shopping")).toHaveClass(/active/);
    await expect(page.locator('.nav-link[data-section="shopping"]')).toHaveClass(/active/);

    expect(errors).toEqual([]);
  });

  test("3. My Pantry validation blocks invalid items and CRUD + search/filter work", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");
    await page.click('.nav-link[data-section="pantry"]');

    // Form hidden initially
    await expect(page.locator("#pantryFormCard")).toBeHidden();
    const initialRows = await page.locator("#pantryTableBody tr").count();
    expect(initialRows).toBe(8);

    // Open form and test validations
    await page.click("#openAddFormBtn");
    await expect(page.locator("#pantryFormCard")).toBeVisible();

    // Empty name
    await page.fill("#itemName", "   ");
    await page.fill("#itemExpiry", getDateOffset(5));
    await page.click("#formSubmitBtn");
    await expect(page.locator("#pantryFormError")).toContainText("Food item name cannot be empty.");

    // Zero quantity
    await page.fill("#itemName", "Carrots");
    await page.fill("#itemQuantity", "0");
    await page.click("#formSubmitBtn");
    await expect(page.locator("#pantryFormError")).toContainText("Quantity must be greater than zero.");

    // Negative quantity
    await page.fill("#itemQuantity", "-5");
    await page.click("#formSubmitBtn");
    await expect(page.locator("#pantryFormError")).toContainText("Quantity must be greater than zero.");

    // Expiry earlier than purchase date
    await page.fill("#itemQuantity", "2");
    await page.fill("#itemPurchaseDate", getDateOffset(5));
    await page.fill("#itemExpiry", getDateOffset(1));
    await page.click("#formSubmitBtn");
    await expect(page.locator("#pantryFormError")).toContainText("Expiry date cannot be earlier than purchase date.");

    // Verify no invalid items were added
    expect(await page.locator("#pantryTableBody tr").count()).toBe(8);

    // Cancel and re-open to add valid item
    await page.click("#cancelFormBtn");
    await expect(page.locator("#pantryFormCard")).toBeHidden();

    await addPantryItem(page, {
      name: "Organic Carrots",
      category: "Vegetable",
      quantity: 3,
      unit: "kg",
      purchaseDate: getDateOffset(0),
      expiryDate: getDateOffset(2)
    });

    await expect(page.locator("#toastMessage")).toContainText('"Organic Carrots" added to your pantry!');
    await expect(page.locator("#pantryTableBody tr")).toHaveCount(9);

    // Search + Category filter combined
    await page.fill("#pantrySearch", "Carrots");
    await page.selectOption("#pantryCategoryFilter", "Vegetable");
    await expect(page.locator("#pantryTableBody tr")).toHaveCount(1);
    await expect(page.locator("#pantryTableBody")).toContainText("Organic Carrots");

    await page.selectOption("#pantryCategoryFilter", "Dairy");
    await expect(page.locator("#pantryTableBody")).toContainText("No matching pantry items found.");

    // Reset filters
    await page.fill("#pantrySearch", "");
    await page.selectOption("#pantryCategoryFilter", "all");
    await expect(page.locator("#pantryTableBody tr")).toHaveCount(9);

    // Edit item
    const carrotRow = page.locator("#pantryTableBody tr", { hasText: "Organic Carrots" });
    await carrotRow.locator('button:has-text("Edit")').click();
    await expect(page.locator("#pantryFormCard")).toBeVisible();
    await expect(page.locator("#itemName")).toHaveValue("Organic Carrots");
    await page.fill("#itemQuantity", "6");
    await page.fill("#itemExpiry", getDateOffset(10));
    await page.click("#formSubmitBtn");

    await expect(page.locator("#toastMessage")).toContainText('"Organic Carrots" updated successfully!');
    await expect(carrotRow).toContainText("6 kg");
    await expect(carrotRow).toContainText("Fresh");

    // Delete item with confirmation modal (test Cancel first, then Confirm)
    await carrotRow.locator('button:has-text("Delete")').click();
    await expect(page.locator("#deleteConfirmModal")).toBeVisible();
    await page.click("#cancelDeleteBtn");
    await expect(page.locator("#deleteConfirmModal")).toBeHidden();
    await expect(page.locator("#pantryTableBody tr")).toHaveCount(9);

    await carrotRow.locator('button:has-text("Delete")').click();
    await page.click("#confirmDeleteBtn");
    await expect(page.locator("#toastMessage")).toContainText('"Organic Carrots" was deleted from your pantry.');
    await expect(page.locator("#pantryTableBody tr")).toHaveCount(8);

    expect(errors).toEqual([]);
  });

  test("4. Expiry Tracker calculates Fresh, Expiring Soon, and Expired statuses and counts accurately", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");
    await page.click('.nav-link[data-section="pantry"]');

    // Add 4 items covering past, today, within 3 days, and > 3 days
    await addPantryItem(page, {
      name: "Test Past Yogurt",
      category: "Dairy",
      quantity: 1,
      unit: "packets",
      purchaseDate: getDateOffset(-10),
      expiryDate: getDateOffset(-3)
    });
    await addPantryItem(page, {
      name: "Test Today Muffin",
      category: "Other",
      quantity: 2,
      unit: "pieces",
      purchaseDate: getDateOffset(-2),
      expiryDate: getDateOffset(0)
    });
    await addPantryItem(page, {
      name: "Test Soon Berries",
      category: "Fruit",
      quantity: 1,
      unit: "packets",
      purchaseDate: getDateOffset(-1),
      expiryDate: getDateOffset(2)
    });
    await addPantryItem(page, {
      name: "Test Fresh Pasta",
      category: "Grain",
      quantity: 1,
      unit: "kg",
      purchaseDate: getDateOffset(0),
      expiryDate: getDateOffset(10)
    });

    await page.click('.nav-link[data-section="expiry"]');

    // Initial was 3 fresh, 4 expiring, 1 expired; added 1 fresh, 2 expiring, 1 expired -> 4, 6, 2
    await expect(page.locator("#expiryFreshCount")).toHaveText("4");
    await expect(page.locator("#expirySoonCount")).toHaveText("6");
    await expect(page.locator("#expiryExpiredCount")).toHaveText("2");

    const pastRow = page.locator("#expiryTableBody tr", { hasText: "Test Past Yogurt" });
    await expect(pastRow).toContainText("Expired");

    const todayRow = page.locator("#expiryTableBody tr", { hasText: "Test Today Muffin" });
    await expect(todayRow).toContainText("Expires today");
    await expect(todayRow).toContainText("Expiring Soon");

    const soonRow = page.locator("#expiryTableBody tr", { hasText: "Test Soon Berries" });
    await expect(soonRow).toContainText("2 days left");
    await expect(soonRow).toContainText("Expiring Soon");

    const freshRow = page.locator("#expiryTableBody tr", { hasText: "Test Fresh Pasta" });
    await expect(freshRow).toContainText("10 days left");
    await expect(freshRow).toContainText("Fresh");

    // Verify filter tabs
    await page.click('#expiryFilterTabs button[data-filter="fresh"]');
    await expect(page.locator("#expiryTableBody tr")).toHaveCount(4);
    await page.click('#expiryFilterTabs button[data-filter="expiring"]');
    await expect(page.locator("#expiryTableBody tr")).toHaveCount(6);
    await page.click('#expiryFilterTabs button[data-filter="expired"]');
    await expect(page.locator("#expiryTableBody tr")).toHaveCount(2);

    expect(errors).toEqual([]);
  });

  test("5. Use First excludes expired items, sorts nearest expiry first, and highlights nearest item", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");
    await page.click('.nav-link[data-section="use-first"]');

    // Initial sample has 8 items total, 1 expired (Greek Yogurt) -> 7 non-expired items
    const cards = page.locator("#useFirstGrid .feature-card");
    await expect(cards).toHaveCount(7);

    // Expired item should NOT appear
    await expect(page.locator("#useFirstGrid")).not.toContainText("Greek Yogurt");

    // First card must be highlighted as nearest expiry
    const firstCard = cards.first();
    await expect(firstCard).toHaveClass(/nearest-expiry-card/);
    await expect(firstCard).toContainText("Nearest Expiry");
    await expect(firstCard).toContainText("Whole Wheat Bread");
    await expect(firstCard).toContainText("Expires today");

    // Verify ascending expiry order across cards
    const daysValues = await cards.evaluateAll((els) =>
      els.map((el) => {
        const text = el.textContent || "";
        if (text.includes("Expires today")) return 0;
        const m = text.match(/(\d+)\s+day/);
        return m ? Number(m[1]) : 9999;
      })
    );
    for (let i = 1; i < daysValues.length; i++) {
      expect(daysValues[i]).toBeGreaterThanOrEqual(daysValues[i - 1]);
    }

    // Mark first item as used -> removes card and increments saved counter
    await firstCard.locator('button:has-text("Mark as Used")').click();
    await expect(page.locator("#savedCount")).toHaveText("3");
    await expect(cards).toHaveCount(6);

    expect(errors).toEqual([]);
  });

  test("6. Recipe Suggestions calculates percentages accurately, shows modal instructions, and handles empty pantry", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");

    // Add Banana to pantry so Banana Smoothie becomes 75% (Banana, Milk, Yogurt available; Honey missing)
    await page.click('.nav-link[data-section="pantry"]');
    await addPantryItem(page, {
      name: "Banana",
      category: "Fruit",
      quantity: 4,
      unit: "pieces",
      purchaseDate: getDateOffset(0),
      expiryDate: getDateOffset(4)
    });

    await page.click('.nav-link[data-section="recipes"]');
    const smoothieCard = page.locator("#recipesGrid .feature-card", { hasText: "Banana Smoothie" });
    await expect(smoothieCard).toContainText("75% Match");
    await expect(smoothieCard).toContainText("Banana");
    await expect(smoothieCard).toContainText("Milk");
    await expect(smoothieCard).toContainText("Yogurt");
    await expect(smoothieCard).toContainText("Honey");

    // Open recipe modal and verify instructions
    await smoothieCard.locator('button:has-text("View Recipe")').click();
    await expect(page.locator("#recipeDetailModal")).toBeVisible();
    await expect(page.locator("#recipeModalTitle")).toHaveText("Banana Smoothie");
    await expect(page.locator("#recipeModalMatch")).toHaveText("75% Match");
    await expect(page.locator("#recipeModalSteps li")).toHaveCount(4);
    await page.click("#closeRecipeModalBtn");
    await expect(page.locator("#recipeDetailModal")).toBeHidden();

    // Test empty-pantry scenario by deleting all pantry items
    await page.click('.nav-link[data-section="pantry"]');
    while ((await page.locator('#pantryTableBody button:has-text("Delete")').count()) > 0) {
      await page.locator('#pantryTableBody button:has-text("Delete")').first().click();
      await page.click("#confirmDeleteBtn");
    }

    await page.click('.nav-link[data-section="recipes"]');
    await expect(page.locator("#recipesGrid")).toContainText("No pantry ingredients are available yet.");

    expect(errors).toEqual([]);
  });

  test("7. Shopping List validates input, supports add/edit/purchase/delete, and updates counts", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");
    await page.click('.nav-link[data-section="shopping"]');

    // Initial sample: 3 total, 2 pending, 1 purchased
    await expect(page.locator("#shopTotalCount")).toHaveText("3");
    await expect(page.locator("#shopPendingCount")).toHaveText("2");
    await expect(page.locator("#shopPurchasedCount")).toHaveText("1");

    // Validation checks
    await page.click("#openShopFormBtn");
    await page.fill("#shopItemName", "   ");
    await page.click("#shopFormSubmitBtn");
    await expect(page.locator("#shoppingFormError")).toContainText("Item name cannot be empty.");

    await page.fill("#shopItemName", "Olive Oil");
    await page.fill("#shopItemQty", "0");
    await page.click("#shopFormSubmitBtn");
    await expect(page.locator("#shoppingFormError")).toContainText("Quantity must be greater than zero.");

    await page.fill("#shopItemQty", "-2");
    await page.click("#shopFormSubmitBtn");
    await expect(page.locator("#shoppingFormError")).toContainText("Quantity must be greater than zero.");

    // Valid add
    await page.fill("#shopItemQty", "1");
    await page.selectOption("#shopItemUnit", "litre");
    await page.click("#shopFormSubmitBtn");

    await expect(page.locator("#shopTotalCount")).toHaveText("4");
    await expect(page.locator("#shopPendingCount")).toHaveText("3");
    await expect(page.locator("#shopPurchasedCount")).toHaveText("1");

    const oilRow = page.locator("#shoppingTableBody tr", { hasText: "Olive Oil" });
    await expect(oilRow).toContainText("Pending");

    // Edit item
    await oilRow.locator('button:has-text("Edit")').click();
    await page.fill("#shopItemQty", "2");
    await page.selectOption("#shopItemUnit", "packets");
    await page.click("#shopFormSubmitBtn");
    await expect(oilRow).toContainText("2");
    await expect(oilRow).toContainText("packets");

    // Mark as purchased
    await oilRow.locator(".shopping-checkbox").check();
    await expect(oilRow).toHaveClass(/purchased-row/);
    await expect(oilRow).toContainText("Purchased");
    await expect(page.locator("#shopPendingCount")).toHaveText("2");
    await expect(page.locator("#shopPurchasedCount")).toHaveText("2");

    // Delete item with confirmation
    await oilRow.locator('button:has-text("Delete")').click();
    await expect(page.locator("#deleteConfirmModal")).toBeVisible();
    await page.click("#confirmDeleteBtn");
    await expect(page.locator("#shopTotalCount")).toHaveText("3");
    await expect(page.locator("#shopPendingCount")).toHaveText("2");
    await expect(page.locator("#shopPurchasedCount")).toHaveText("1");

    expect(errors).toEqual([]);
  });

  test("8. Cross-page integration syncs Pantry changes across Dashboard, Expiry Tracker, Use First, and Recipes", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.goto("/");

    // Add "Potato" expiring in 2 days (Expiring Soon)
    await page.click('.nav-link[data-section="pantry"]');
    await addPantryItem(page, {
      name: "Potato",
      category: "Vegetable",
      quantity: 2,
      unit: "kg",
      purchaseDate: getDateOffset(0),
      expiryDate: getDateOffset(2)
    });

    // Dashboard reflects 9 total, 5 expiring soon
    await page.click('.nav-link[data-section="dashboard"]');
    await expect(page.locator("#statTotal")).toHaveText("9");
    await expect(page.locator("#statExpiring")).toHaveText("5");

    // Expiry Tracker includes Potato as Expiring Soon
    await page.click('.nav-link[data-section="expiry"]');
    await expect(page.locator("#expirySoonCount")).toHaveText("5");
    await expect(page.locator("#expiryTableBody tr", { hasText: "Potato" })).toContainText("Expiring Soon");

    // Use First includes Potato (non-expired)
    await page.click('.nav-link[data-section="use-first"]');
    await expect(page.locator("#useFirstGrid")).toContainText("Potato");

    // Recipe Suggestions updates Potato Curry from 25% to 50% (Potato + Tomatoes)
    await page.click('.nav-link[data-section="recipes"]');
    const curryCard = page.locator("#recipesGrid .feature-card", { hasText: "Potato Curry" });
    await expect(curryCard).toContainText("50% Match");

    // Edit Potato to expire in 15 days (Fresh)
    await page.click('.nav-link[data-section="pantry"]');
    const potatoRow = page.locator("#pantryTableBody tr", { hasText: "Potato" });
    await potatoRow.locator('button:has-text("Edit")').click();
    await page.fill("#itemExpiry", getDateOffset(15));
    await page.click("#formSubmitBtn");

    await page.click('.nav-link[data-section="dashboard"]');
    await expect(page.locator("#statFresh")).toHaveText("4");
    await expect(page.locator("#statExpiring")).toHaveText("4");

    await page.click('.nav-link[data-section="expiry"]');
    await expect(page.locator("#expiryFreshCount")).toHaveText("4");
    await expect(page.locator("#expiryTableBody tr", { hasText: "Potato" })).toContainText("Fresh");

    // Delete Potato and verify removal across all pages
    await page.click('.nav-link[data-section="pantry"]');
    await potatoRow.locator('button:has-text("Delete")').click();
    await page.click("#confirmDeleteBtn");

    await page.click('.nav-link[data-section="dashboard"]');
    await expect(page.locator("#statTotal")).toHaveText("8");
    await expect(page.locator("#statFresh")).toHaveText("3");

    await page.click('.nav-link[data-section="expiry"]');
    await expect(page.locator("#expiryTableBody")).not.toContainText("Potato");

    await page.click('.nav-link[data-section="use-first"]');
    await expect(page.locator("#useFirstGrid")).not.toContainText("Potato");

    await page.click('.nav-link[data-section="recipes"]');
    await expect(curryCard).toContainText("25% Match");

    expect(errors).toEqual([]);
  });

  test("9. Responsive layout & overflow check on Desktop (1280x800) and Mobile (390x844)", async ({ page }) => {
    const errors = attachErrorTrackers(page);
    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto("/");

    const sectionKeys = ["dashboard", "pantry", "expiry", "use-first", "recipes", "shopping"];
    for (const key of sectionKeys) {
      await page.click(`.nav-link[data-section="${key}"]`);
      const docOverflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
      expect(docOverflow).toBe(false);

      // Verify tables inside active section do not clip horizontally at desktop 1280x800
      const tableOverflow = await page.evaluate((secKey) => {
        const wrapper = document.querySelector(`#section-${secKey} .table-wrapper`);
        if (!wrapper) return false;
        return wrapper.scrollWidth > wrapper.clientWidth;
      }, key);
      expect(tableOverflow).toBe(false);
    }

    // Mobile check (390x844)
    await page.setViewportSize({ width: 390, height: 844 });
    await page.click("#menuToggleBtn");
    await expect(page.locator("#sidebar")).toHaveClass(/open/);
    await page.click('.nav-link[data-section="shopping"]');
    await expect(page.locator("#sidebar")).not.toHaveClass(/open/);

    for (const key of sectionKeys) {
      await page.click("#menuToggleBtn");
      await page.click(`.nav-link[data-section="${key}"]`);
      const mobileOverflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
      expect(mobileOverflow).toBe(false);
    }

    expect(errors).toEqual([]);
  });
});
