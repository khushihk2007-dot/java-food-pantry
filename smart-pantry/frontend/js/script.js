/* ==========================================================================
   Smart Pantry - Frontend JavaScript (Beginner-Friendly Vanilla JS)
   Note: Currently uses TEMPORARY SAMPLE DATA stored in memory.
   In the next stage, this data will come from our Java Spring Boot API
   connected to Supabase PostgreSQL via JDBC.
   ========================================================================== */

// ---------------------- 1. HELPER FOR SAMPLE DATES ----------------------
// Returns a YYYY-MM-DD date string relative to today so sample statuses
// (Expired, Expiring Soon, Fresh) always preview properly.
function getRelativeDate(daysOffset) {
  const date = new Date();
  date.setDate(date.getDate() + daysOffset);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

// ---------------------- 2. TEMPORARY SAMPLE DATA ----------------------
// TODO: Replace this array with fetch() calls to Java backend (/api/pantry)
let pantryItems = [
  { id: 1, name: "Fresh Spinach", category: "Vegetable", quantity: 1, unit: "packets", purchaseDate: getRelativeDate(-4), expiryDate: getRelativeDate(1) },
  { id: 2, name: "Whole Milk", category: "Dairy", quantity: 1, unit: "litre", purchaseDate: getRelativeDate(-5), expiryDate: getRelativeDate(2) },
  { id: 3, name: "Whole Wheat Bread", category: "Other", quantity: 1, unit: "packets", purchaseDate: getRelativeDate(-4), expiryDate: getRelativeDate(0) },
  { id: 4, name: "Greek Yogurt", category: "Dairy", quantity: 2, unit: "packets", purchaseDate: getRelativeDate(-10), expiryDate: getRelativeDate(-2) },
  { id: 5, name: "Brown Rice", category: "Grain", quantity: 2, unit: "kg", purchaseDate: getRelativeDate(-15), expiryDate: getRelativeDate(25) },
  { id: 6, name: "Ripe Apples", category: "Fruit", quantity: 6, unit: "pieces", purchaseDate: getRelativeDate(-3), expiryDate: getRelativeDate(7) },
  { id: 7, name: "Ripe Tomatoes", category: "Vegetable", quantity: 5, unit: "pieces", purchaseDate: getRelativeDate(-2), expiryDate: getRelativeDate(3) },
  { id: 8, name: "Canned Chickpeas", category: "Packaged Food", quantity: 3, unit: "packets", purchaseDate: getRelativeDate(-20), expiryDate: getRelativeDate(90) }
];

// Counter for next item ID when adding new items locally
let nextPantryId = 9;

// Stores the item ID and list type ("pantry" or "shopping") waiting for delete confirmation
let pendingDeleteId = null;
let pendingDeleteType = "pantry";

// Tracks how many expiring items the user marked as used in this session
let itemsSavedCount = 2;

// Predefined basic recipes for Recipe Suggestions page
const sampleRecipes = [
  {
    id: 101,
    name: "Vegetable Fried Rice",
    prepTime: "20 mins",
    description: "Quick stir-fried rice packed with fresh vegetables and aromatic garlic.",
    ingredients: ["Rice", "Spinach", "Tomatoes", "Garlic"],
    instructions: [
      "Cook the rice (or use leftover cooked rice) and let it cool slightly.",
      "Heat 1 tablespoon of oil in a pan and sauté chopped garlic for 30 seconds.",
      "Add chopped spinach and diced tomatoes, cooking until soft.",
      "Toss in the rice, stir well on medium-high heat for 4–5 minutes, season with salt, and serve warm."
    ]
  },
  {
    id: 102,
    name: "Banana Smoothie",
    prepTime: "5 mins",
    description: "Creamy, refreshing fruit smoothie made in minutes.",
    ingredients: ["Banana", "Milk", "Yogurt", "Honey"],
    instructions: [
      "Peel and slice ripe bananas into a blender jar.",
      "Pour in chilled milk and add yogurt for creaminess.",
      "Add honey to taste and blend until completely smooth.",
      "Pour into a glass and enjoy immediately."
    ]
  },
  {
    id: 103,
    name: "Potato Curry",
    prepTime: "25 mins",
    description: "Comforting homestyle potato curry simmered in a spiced tomato gravy.",
    ingredients: ["Potato", "Tomatoes", "Onion", "Garlic"],
    instructions: [
      "Peel and cube potatoes into bite-sized pieces.",
      "Sauté chopped onions and garlic in a pot until golden.",
      "Add diced tomatoes and cook until soft, then stir in basic spices.",
      "Add potatoes and 1 cup of water, cover, and simmer for 15 minutes until tender."
    ]
  },
  {
    id: 104,
    name: "Vegetable Sandwich",
    prepTime: "10 mins",
    description: "Fresh and crispy layered sandwich great for breakfast or lunch.",
    ingredients: ["Bread", "Tomatoes", "Spinach", "Butter"],
    instructions: [
      "Lightly spread butter on slices of bread.",
      "Layer washed spinach leaves and sliced tomatoes on one slice.",
      "Sprinkle a pinch of salt and black pepper, then top with the second slice.",
      "Toast lightly in a pan if desired, cut in half, and serve."
    ]
  },
  {
    id: 105,
    name: "Dal Rice",
    prepTime: "25 mins",
    description: "Wholesome comfort meal pairing spiced lentils with steamed rice.",
    ingredients: ["Lentils", "Rice", "Tomatoes", "Garlic"],
    instructions: [
      "Rinse lentils and rice thoroughly in clean water.",
      "Boil lentils with chopped tomatoes until soft and creamy.",
      "Cook rice separately in a pot until fluffy.",
      "Temper the cooked lentils with sautéed garlic in oil and serve over warm rice."
    ]
  },
  {
    id: 106,
    name: "Fruit Salad",
    prepTime: "8 mins",
    description: "Fresh bowl of chopped seasonal fruits with a light yogurt drizzle.",
    ingredients: ["Apples", "Banana", "Yogurt", "Honey"],
    instructions: [
      "Wash and chop apples and bananas into bite-sized pieces.",
      "Place the chopped fruit into a large mixing bowl.",
      "Spoon yogurt over the fruit and drizzle lightly with honey.",
      "Toss gently to combine and serve chilled."
    ]
  }
];

// Temporary shopping list data array
let shoppingItems = [
  { id: 1, name: "Butter", quantity: 200, unit: "g", purchased: false },
  { id: 2, name: "Garlic", quantity: 1, unit: "packets", purchased: false },
  { id: 3, name: "Banana", quantity: 6, unit: "pieces", purchased: true }
];
let nextShoppingId = 4;

// Current active filters
let currentExpiryFilter = "all";
let currentRecipeFilter = "all";

// Metadata for page header titles when switching sections
const sectionInfo = {
  dashboard: {
    title: "Dashboard",
    subtitle: "Overview of your pantry inventory and expiry status"
  },
  pantry: {
    title: "My Pantry",
    subtitle: "Add, edit, search, and manage all food items in your kitchen"
  },
  expiry: {
    title: "Expiry Tracker",
    subtitle: "Keep track of food freshness and expiry dates."
  },
  "use-first": {
    title: "Use First",
    subtitle: "Prioritise food items that are closest to their expiry dates."
  },
  recipes: {
    title: "Recipe Suggestions",
    subtitle: "Discover recipes using ingredients available in your pantry."
  },
  shopping: {
    title: "Shopping List",
    subtitle: "Keep track of the food items you need to buy."
  }
};

// ---------------------- 3. UTILITY FUNCTIONS ----------------------
// Escapes special HTML characters to keep rendered text safe
function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text;
  return div.innerHTML;
}

// Calculates whole days between today and an item's expiry date
function getDaysRemaining(expiryDateStr) {
  const today = new Date();
  today.setHours(0, 0, 0, 0);

  const parts = expiryDateStr.split("-");
  const expiry = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
  expiry.setHours(0, 0, 0, 0);

  const diffMs = expiry - today;
  return Math.round(diffMs / (1000 * 60 * 60 * 24));
}

// Returns status label, category key, and CSS badge class based on days left
function getExpiryStatus(daysLeft) {
  if (daysLeft < 0) {
    return { key: "expired", label: "Expired", badgeClass: "badge-expired" };
  }
  if (daysLeft <= 3) {
    return { key: "expiring", label: "Expiring Soon", badgeClass: "badge-warning" };
  }
  return { key: "fresh", label: "Fresh", badgeClass: "badge-fresh" };
}

// Formats days remaining into easy-to-read text
function formatDaysText(daysLeft) {
  if (daysLeft < -1) return `Expired ${Math.abs(daysLeft)} days ago`;
  if (daysLeft === -1) return "Expired yesterday";
  if (daysLeft === 0) return "Expires today";
  if (daysLeft === 1) return "1 day left";
  return `${daysLeft} days left`;
}

// Shows a temporary notification message at the top of the page
let toastTimer = null;
function showToast(message) {
  const toast = document.getElementById("toastMessage");
  toast.textContent = message;
  toast.classList.remove("hidden");

  clearTimeout(toastTimer);
  toastTimer = setTimeout(function () {
    toast.classList.add("hidden");
  }, 3000);
}

// ---------------------- 4. NAVIGATION & MOBILE MENU ----------------------
function switchSection(sectionName) {
  // Update active button in sidebar
  const navLinks = document.querySelectorAll(".nav-link");
  navLinks.forEach(function (btn) {
    if (btn.dataset.section === sectionName) {
      btn.classList.add("active");
    } else {
      btn.classList.remove("active");
    }
  });

  // Show only the selected section
  const sections = document.querySelectorAll(".page-section");
  sections.forEach(function (sec) {
    if (sec.id === "section-" + sectionName) {
      sec.classList.add("active");
    } else {
      sec.classList.remove("active");
    }
  });

  // Update top bar heading
  const info = sectionInfo[sectionName];
  if (info) {
    document.getElementById("pageTitle").textContent = info.title;
    document.getElementById("pageSubtitle").textContent = info.subtitle;
  }

  // Recalculate expiry statuses from today's date whenever a section is opened
  renderAll();

  // Close mobile sidebar if open and scroll cleanly to the top
  closeMobileSidebar();
  window.scrollTo(0, 0);
}

function openMobileSidebar() {
  document.getElementById("sidebar").classList.add("open");
  document.getElementById("sidebarOverlay").classList.add("open");
}

function closeMobileSidebar() {
  document.getElementById("sidebar").classList.remove("open");
  document.getElementById("sidebarOverlay").classList.remove("open");
}

// ---------------------- 5. RENDER ALL SECTIONS ----------------------
function renderAll() {
  renderDashboard();
  renderPantryTable();
  renderExpiryTracker();
  renderUseFirst();
  renderRecipes();
  renderShoppingList();
}

// 5A. Render Dashboard Summary Cards and Preview Panels
function renderDashboard() {
  let freshCount = 0;
  let expiringCount = 0;
  let expiredCount = 0;

  pantryItems.forEach(function (item) {
    const status = getExpiryStatus(getDaysRemaining(item.expiryDate));
    if (status.key === "fresh") freshCount++;
    else if (status.key === "expiring") expiringCount++;
    else expiredCount++;
  });

  document.getElementById("statTotal").textContent = pantryItems.length;
  document.getElementById("statFresh").textContent = freshCount;
  document.getElementById("statExpiring").textContent = expiringCount;
  document.getElementById("statExpired").textContent = expiredCount;

  // Priority Use First preview (up to 4 items expiring soonest)
  const useFirstContainer = document.getElementById("dashboardUseFirstList");
  const urgentItems = pantryItems
    .filter(function (item) {
      return getDaysRemaining(item.expiryDate) <= 3;
    })
    .sort(function (a, b) {
      return getDaysRemaining(a.expiryDate) - getDaysRemaining(b.expiryDate);
    })
    .slice(0, 4);

  if (urgentItems.length === 0) {
    useFirstContainer.innerHTML = '<p class="empty-state">Great job! No urgent items expiring right now.</p>';
  } else {
    useFirstContainer.innerHTML = urgentItems
      .map(function (item) {
        const days = getDaysRemaining(item.expiryDate);
        const status = getExpiryStatus(days);
        return `
          <div class="mini-list-item">
            <div>
              <div class="mini-item-title">${escapeHtml(item.name)}</div>
              <div class="mini-item-meta">${item.quantity} ${escapeHtml(item.unit)} · ${formatDaysText(days)}</div>
            </div>
            <span class="badge ${status.badgeClass}">${status.label}</span>
          </div>
        `;
      })
      .join("");
  }

  // Recent pantry additions preview (latest 4 items)
  const recentContainer = document.getElementById("dashboardRecentList");
  const recentItems = pantryItems.slice(-4).reverse();

  if (recentItems.length === 0) {
    recentContainer.innerHTML = '<p class="empty-state">Your pantry is empty. Add your first item!</p>';
  } else {
    recentContainer.innerHTML = recentItems
      .map(function (item) {
        const days = getDaysRemaining(item.expiryDate);
        const status = getExpiryStatus(days);
        return `
          <div class="mini-list-item">
            <div>
              <div class="mini-item-title">${escapeHtml(item.name)}</div>
              <div class="mini-item-meta">${escapeHtml(item.category)} · ${item.quantity} ${escapeHtml(item.unit)}</div>
            </div>
            <span class="badge ${status.badgeClass}">${item.expiryDate}</span>
          </div>
        `;
      })
      .join("");
  }
}

// 5B. Render My Pantry Table
function renderPantryTable() {
  const tableBody = document.getElementById("pantryTableBody");
  const searchQuery = document.getElementById("pantrySearch").value.trim().toLowerCase();
  const categoryFilter = document.getElementById("pantryCategoryFilter").value;

  const filteredItems = pantryItems.filter(function (item) {
    const matchesSearch = item.name.toLowerCase().includes(searchQuery);
    const matchesCategory = categoryFilter === "all" || item.category === categoryFilter;
    return matchesSearch && matchesCategory;
  });

  if (filteredItems.length === 0) {
    tableBody.innerHTML = '<tr><td colspan="7" class="empty-state">No matching pantry items found.</td></tr>';
    return;
  }

  tableBody.innerHTML = filteredItems
    .map(function (item) {
      const days = getDaysRemaining(item.expiryDate);
      const status = getExpiryStatus(days);
      return `
        <tr>
          <td><strong>${escapeHtml(item.name)}</strong></td>
          <td>${escapeHtml(item.category)}</td>
          <td>${item.quantity} ${escapeHtml(item.unit)}</td>
          <td>${item.purchaseDate}</td>
          <td>${item.expiryDate}</td>
          <td><span class="badge ${status.badgeClass}">${status.label}</span></td>
          <td>
            <div class="action-buttons">
              <button class="btn btn-secondary btn-sm" onclick="startEditItem(${item.id})">Edit</button>
              <button class="btn btn-danger btn-sm" onclick="requestDeletePantryItem(${item.id})">Delete</button>
            </div>
          </td>
        </tr>
      `;
    })
    .join("");
}

// 5C. Render Expiry Tracker Summary Cards and Table
function renderExpiryTracker() {
  const tableBody = document.getElementById("expiryTableBody");

  // Calculate Fresh, Expiring Soon, and Expired counts from pantryItems
  let freshCount = 0;
  let expiringSoonCount = 0;
  let expiredCount = 0;

  pantryItems.forEach(function (item) {
    const status = getExpiryStatus(getDaysRemaining(item.expiryDate));
    if (status.key === "fresh") freshCount++;
    else if (status.key === "expiring") expiringSoonCount++;
    else expiredCount++;
  });

  document.getElementById("expiryFreshCount").textContent = freshCount;
  document.getElementById("expirySoonCount").textContent = expiringSoonCount;
  document.getElementById("expiryExpiredCount").textContent = expiredCount;

  // Sort items so the earliest expiry dates appear at the top
  const sortedItems = pantryItems.slice().sort(function (a, b) {
    return getDaysRemaining(a.expiryDate) - getDaysRemaining(b.expiryDate);
  });

  const filteredItems = sortedItems.filter(function (item) {
    if (currentExpiryFilter === "all") return true;
    const status = getExpiryStatus(getDaysRemaining(item.expiryDate));
    return status.key === currentExpiryFilter;
  });

  if (filteredItems.length === 0) {
    tableBody.innerHTML = '<tr><td colspan="6" class="empty-state">No pantry items found in this expiry category.</td></tr>';
    return;
  }

  tableBody.innerHTML = filteredItems
    .map(function (item) {
      const days = getDaysRemaining(item.expiryDate);
      const status = getExpiryStatus(days);
      return `
        <tr>
          <td><strong>${escapeHtml(item.name)}</strong></td>
          <td>${escapeHtml(item.category)}</td>
          <td>${item.quantity} ${escapeHtml(item.unit)}</td>
          <td>${item.expiryDate}</td>
          <td>${formatDaysText(days)}</td>
          <td><span class="badge ${status.badgeClass}">${status.label}</span></td>
        </tr>
      `;
    })
    .join("");
}

// 5D. Render Use First Page (All non-expired items sorted nearest expiry first)
function renderUseFirst() {
  document.getElementById("savedCount").textContent = itemsSavedCount;
  const grid = document.getElementById("useFirstGrid");

  // Keep only non-expired items (0 or more days remaining) and sort nearest first
  const nonExpiredItems = pantryItems
    .filter(function (item) {
      return getDaysRemaining(item.expiryDate) >= 0;
    })
    .sort(function (a, b) {
      return getDaysRemaining(a.expiryDate) - getDaysRemaining(b.expiryDate);
    });

  if (nonExpiredItems.length === 0) {
    grid.innerHTML = `
      <div class="card">
        <p class="empty-state">No non-expired items in your pantry right now. Add fresh food items in My Pantry to track them here.</p>
      </div>
    `;
    return;
  }

  grid.innerHTML = nonExpiredItems
    .map(function (item, index) {
      const days = getDaysRemaining(item.expiryDate);
      const status = getExpiryStatus(days);
      const isNearest = index === 0;

      // Highlight the nearest-expiry item (first item after sorting)
      let cardClass = "";
      if (isNearest) {
        cardClass = "nearest-expiry-card";
      } else if (days <= 3) {
        cardClass = "urgent-card";
      }

      const priorityTag = isNearest
        ? '<span class="priority-tag">Nearest Expiry · Use First</span>'
        : "";

      return `
        <div class="feature-card ${cardClass}">
          <div>
            ${priorityTag}
            <div class="feature-card-top">
              <h4>${escapeHtml(item.name)}</h4>
              <span class="badge ${status.badgeClass}">${formatDaysText(days)}</span>
            </div>
            <p class="card-meta"><strong>Category:</strong> ${escapeHtml(item.category)}</p>
            <p class="card-meta"><strong>Quantity:</strong> ${item.quantity} ${escapeHtml(item.unit)}</p>
            <p class="card-meta"><strong>Expiry Date:</strong> ${item.expiryDate}</p>
            <p class="card-meta"><strong>Days Remaining:</strong> ${formatDaysText(days)}</p>
          </div>
          <div class="card-actions">
            <button class="btn btn-primary btn-sm" onclick="markItemAsUsed(${item.id})">Mark as Used</button>
            <button class="btn btn-secondary btn-sm" onclick="switchSection('recipes')">Find Recipes</button>
          </div>
        </div>
      `;
    })
    .join("");
}

// 5E. Render Recipe Suggestions (Matches against pantryItems from Step 3)
// Helper function to evaluate one recipe against current pantryItems
function evaluateRecipeMatch(recipe) {
  const availableIngredients = [];
  const missingIngredients = [];
  let usesExpiringItem = false;

  recipe.ingredients.forEach(function (ingName) {
    const ingLower = ingName.toLowerCase();
    const matchingPantryItem = pantryItems.find(function (pItem) {
      const pantryLower = pItem.name.toLowerCase();
      return pantryLower.includes(ingLower) || ingLower.includes(pantryLower);
    });

    if (matchingPantryItem) {
      availableIngredients.push(ingName);
      if (getDaysRemaining(matchingPantryItem.expiryDate) <= 3) {
        usesExpiringItem = true;
      }
    } else {
      missingIngredients.push(ingName);
    }
  });

  // Matching Percentage = (Available Required Ingredients / Total Required Ingredients) * 100
  const totalRequired = recipe.ingredients.length;
  const matchPercentage = totalRequired > 0
    ? Math.round((availableIngredients.length / totalRequired) * 100)
    : 0;

  return {
    recipe: recipe,
    availableIngredients: availableIngredients,
    missingIngredients: missingIngredients,
    matchPercentage: matchPercentage,
    usesExpiringItem: usesExpiringItem
  };
}

function renderRecipes() {
  const grid = document.getElementById("recipesGrid");

  // If pantry has no items, show a friendly prompt asking the user to add food items
  if (pantryItems.length === 0) {
    grid.innerHTML = `
      <div class="card">
        <p class="empty-state">No pantry ingredients are available yet. Please add food items in My Pantry to discover matching recipes!</p>
      </div>
    `;
    return;
  }

  const evaluatedRecipes = sampleRecipes
    .map(evaluateRecipeMatch)
    .sort(function (a, b) {
      // Highest matching percentage appears first
      return b.matchPercentage - a.matchPercentage;
    });

  const visibleRecipes = evaluatedRecipes.filter(function (entry) {
    if (currentRecipeFilter === "urgent") return entry.usesExpiringItem;
    return true;
  });

  if (visibleRecipes.length === 0) {
    grid.innerHTML = '<div class="card"><p class="empty-state">No recipes match expiring items right now.</p></div>';
    return;
  }

  grid.innerHTML = visibleRecipes
    .map(function (entry) {
      const availableHtml = entry.availableIngredients.length > 0
        ? entry.availableIngredients
            .map(function (ing) {
              return `<span class="ingredient-tag in-pantry">${escapeHtml(ing)}</span>`;
            })
            .join("")
        : '<span class="muted-text">None available yet</span>';

      const missingHtml = entry.missingIngredients.length > 0
        ? entry.missingIngredients
            .map(function (ing) {
              return `<span class="ingredient-tag missing-ing">${escapeHtml(ing)}</span>`;
            })
            .join("")
        : '<span class="badge badge-fresh">All ingredients ready!</span>';

      const matchBadgeClass = entry.matchPercentage >= 50 ? "badge-fresh" : "badge-warning";

      return `
        <div class="feature-card">
          <div>
            <div class="feature-card-top">
              <h4>${escapeHtml(entry.recipe.name)}</h4>
              <span class="badge ${matchBadgeClass}">${entry.matchPercentage}% Match</span>
            </div>
            <p class="card-meta">${escapeHtml(entry.recipe.description)}</p>

            <div class="recipe-group">
              <span class="recipe-group-label">Available Ingredients (${entry.availableIngredients.length})</span>
              <div class="ingredient-tags">${availableHtml}</div>
            </div>

            <div class="recipe-group">
              <span class="recipe-group-label">Missing Ingredients (${entry.missingIngredients.length})</span>
              <div class="ingredient-tags">${missingHtml}</div>
            </div>
          </div>

          <div class="card-actions">
            <button class="btn btn-primary btn-sm" onclick="openRecipeModal(${entry.recipe.id})">View Recipe</button>
            ${
              entry.missingIngredients.length > 0
                ? `<button class="btn btn-secondary btn-sm" onclick="addMissingIngredients(${entry.recipe.id})">+ Add Missing</button>`
                : ""
            }
          </div>
        </div>
      `;
    })
    .join("");
}

// Opens the Recipe Details modal showing ingredients and step-by-step instructions
function openRecipeModal(recipeId) {
  const recipe = sampleRecipes.find(function (r) {
    return r.id === recipeId;
  });
  if (!recipe) return;

  const matchInfo = evaluateRecipeMatch(recipe);

  document.getElementById("recipeModalTitle").textContent = recipe.name;
  document.getElementById("recipeModalMeta").textContent = "Prep time: " + recipe.prepTime;
  document.getElementById("recipeModalDesc").textContent = recipe.description;
  document.getElementById("recipeModalMatch").textContent = matchInfo.matchPercentage + "% Match";

  const ingredientsList = document.getElementById("recipeModalIngredients");
  ingredientsList.innerHTML = recipe.ingredients
    .map(function (ing) {
      const isAvailable = matchInfo.availableIngredients.includes(ing);
      const statusHtml = isAvailable
        ? '<span class="recipe-ing-status available">(Available in Pantry)</span>'
        : '<span class="recipe-ing-status missing">(Missing)</span>';
      return `<li>${escapeHtml(ing)} ${statusHtml}</li>`;
    })
    .join("");

  const stepsList = document.getElementById("recipeModalSteps");
  stepsList.innerHTML = recipe.instructions
    .map(function (step) {
      return `<li>${escapeHtml(step)}</li>`;
    })
    .join("");

  const addMissingBtn = document.getElementById("recipeModalAddMissingBtn");
  if (matchInfo.missingIngredients.length > 0) {
    addMissingBtn.classList.remove("hidden");
    addMissingBtn.onclick = function () {
      addMissingIngredients(recipe.id);
    };
  } else {
    addMissingBtn.classList.add("hidden");
  }

  document.getElementById("recipeDetailModal").classList.remove("hidden");
}

function closeRecipeModal() {
  document.getElementById("recipeDetailModal").classList.add("hidden");
}

// 5F. Render Shopping List Counts and Table
function renderShoppingList() {
  const tableBody = document.getElementById("shoppingTableBody");

  const totalCount = shoppingItems.length;
  const purchasedCount = shoppingItems.filter(function (item) {
    return item.purchased;
  }).length;
  const pendingCount = totalCount - purchasedCount;

  document.getElementById("shopTotalCount").textContent = totalCount;
  document.getElementById("shopPendingCount").textContent = pendingCount;
  document.getElementById("shopPurchasedCount").textContent = purchasedCount;

  if (shoppingItems.length === 0) {
    tableBody.innerHTML = '<tr><td colspan="6" class="empty-state">Your shopping list is empty. Click "+ Add Item" to add groceries!</td></tr>';
    return;
  }

  tableBody.innerHTML = shoppingItems
    .map(function (item) {
      const rowClass = item.purchased ? "purchased-row" : "";
      const checkedAttr = item.purchased ? "checked" : "";
      const statusBadge = item.purchased
        ? '<span class="badge badge-fresh">Purchased</span>'
        : '<span class="badge badge-warning">Pending</span>';

      return `
        <tr class="${rowClass}">
          <td>
            <input type="checkbox" class="shopping-checkbox" ${checkedAttr} aria-label="Mark ${escapeHtml(item.name)} as purchased" onchange="toggleShoppingItem(${item.id})" />
          </td>
          <td><strong class="shopping-item-title">${escapeHtml(item.name)}</strong></td>
          <td>${item.quantity}</td>
          <td>${escapeHtml(item.unit)}</td>
          <td>${statusBadge}</td>
          <td>
            <div class="action-buttons">
              <button class="btn btn-secondary btn-sm" onclick="startEditShoppingItem(${item.id})">Edit</button>
              <button class="btn btn-danger btn-sm" onclick="requestDeleteShoppingItem(${item.id})">Delete</button>
            </div>
          </td>
        </tr>
      `;
    })
    .join("");
}

// ---------------------- 6. PANTRY CRUD ACTIONS ----------------------
// Shows a validation error message inside the Add/Edit form
function showFormError(message) {
  const errorBox = document.getElementById("pantryFormError");
  errorBox.textContent = message;
  errorBox.classList.remove("hidden");
}

// Hides the validation error message box
function clearFormError() {
  const errorBox = document.getElementById("pantryFormError");
  errorBox.textContent = "";
  errorBox.classList.add("hidden");
}

// Opens the Add Food Item form with fresh default values
function openAddFoodForm() {
  resetPantryForm();
  document.getElementById("itemPurchaseDate").value = getRelativeDate(0);
  document.getElementById("pantryFormCard").classList.remove("hidden");
  document.getElementById("itemName").focus();
}

// Hides and resets the Add/Edit Food Item form
function closePantryForm() {
  resetPantryForm();
  document.getElementById("pantryFormCard").classList.add("hidden");
}

// Validates form fields and saves either a new item or an edited item
function handlePantryFormSubmit(event) {
  event.preventDefault();
  clearFormError();

  const editId = document.getElementById("editItemId").value;
  const name = document.getElementById("itemName").value.trim();
  const category = document.getElementById("itemCategory").value;
  const quantityValue = document.getElementById("itemQuantity").value.trim();
  const quantity = Number(quantityValue);
  const unit = document.getElementById("itemUnit").value;
  const purchaseDate = document.getElementById("itemPurchaseDate").value;
  const expiryDate = document.getElementById("itemExpiry").value;

  // Step-by-step input validation
  if (!name) {
    showFormError("Food item name cannot be empty.");
    return;
  }

  if (!quantityValue || isNaN(quantity) || quantity <= 0) {
    showFormError("Quantity must be greater than zero.");
    return;
  }

  if (!purchaseDate) {
    showFormError("Purchase date is required.");
    return;
  }

  if (!expiryDate) {
    showFormError("Expiry date is required.");
    return;
  }

  if (expiryDate < purchaseDate) {
    showFormError("Expiry date cannot be earlier than purchase date.");
    return;
  }

  if (editId) {
    // Update existing item in pantryItems array
    const idNumber = Number(editId);
    const index = pantryItems.findIndex(function (item) {
      return item.id === idNumber;
    });

    if (index !== -1) {
      pantryItems[index] = {
        id: idNumber,
        name: name,
        category: category,
        quantity: quantity,
        unit: unit,
        purchaseDate: purchaseDate,
        expiryDate: expiryDate
      };
      showToast(`"${name}" updated successfully!`);
    }
  } else {
    // Add new item to pantryItems array
    pantryItems.push({
      id: nextPantryId++,
      name: name,
      category: category,
      quantity: quantity,
      unit: unit,
      purchaseDate: purchaseDate,
      expiryDate: expiryDate
    });
    showToast(`"${name}" added to your pantry!`);
  }

  closePantryForm();
  renderAll();
}

// Opens the form pre-filled with the selected item's details for editing
function startEditItem(itemId) {
  const item = pantryItems.find(function (p) {
    return p.id === itemId;
  });
  if (!item) return;

  clearFormError();

  // Populate all form fields with existing values
  document.getElementById("editItemId").value = item.id;
  document.getElementById("itemName").value = item.name;
  document.getElementById("itemCategory").value = item.category;
  document.getElementById("itemQuantity").value = item.quantity;
  document.getElementById("itemUnit").value = item.unit;
  document.getElementById("itemPurchaseDate").value = item.purchaseDate;
  document.getElementById("itemExpiry").value = item.expiryDate;

  // Show form in Edit mode
  document.getElementById("pantryFormTitle").textContent = "Edit Food Item";
  document.getElementById("formSubmitBtn").textContent = "Save";
  document.getElementById("pantryFormCard").classList.remove("hidden");

  // Scroll smoothly to the form
  document.getElementById("pantryFormCard").scrollIntoView({ behavior: "smooth" });
}

function resetPantryForm() {
  document.getElementById("pantryForm").reset();
  document.getElementById("editItemId").value = "";
  document.getElementById("itemQuantity").value = 1;
  document.getElementById("pantryFormTitle").textContent = "Add Food Item";
  document.getElementById("formSubmitBtn").textContent = "Save";
  clearFormError();
}

// Opens confirmation modal before deleting a pantry item
function requestDeletePantryItem(itemId) {
  const item = pantryItems.find(function (p) {
    return p.id === itemId;
  });
  if (!item) return;

  pendingDeleteId = itemId;
  pendingDeleteType = "pantry";
  document.getElementById("deleteModalTitle").textContent = "Delete Food Item";
  document.getElementById("deleteItemName").textContent = item.name;
  document.getElementById("deleteConfirmModal").classList.remove("hidden");
}

function closeDeleteModal() {
  pendingDeleteId = null;
  document.getElementById("deleteConfirmModal").classList.add("hidden");
}

// Deletes the pantry or shopping item once the user confirms
function confirmDeleteItem() {
  if (pendingDeleteId === null) return;

  if (pendingDeleteType === "shopping") {
    const shopItem = shoppingItems.find(function (s) {
      return s.id === pendingDeleteId;
    });
    if (shopItem) {
      shoppingItems = shoppingItems.filter(function (s) {
        return s.id !== pendingDeleteId;
      });
      if (Number(document.getElementById("editShopItemId").value) === pendingDeleteId) {
        closeShopForm();
      }
      showToast(`"${shopItem.name}" removed from shopping list.`);
      renderShoppingList();
    }
    closeDeleteModal();
    return;
  }

  const item = pantryItems.find(function (p) {
    return p.id === pendingDeleteId;
  });

  if (item) {
    pantryItems = pantryItems.filter(function (p) {
      return p.id !== pendingDeleteId;
    });

    // If the deleted item was currently open in the Edit form, close the form
    if (Number(document.getElementById("editItemId").value) === pendingDeleteId) {
      closePantryForm();
    }

    showToast(`"${item.name}" was deleted from your pantry.`);
    renderAll();
  }

  closeDeleteModal();
}

function markItemAsUsed(itemId) {
  const item = pantryItems.find(function (p) {
    return p.id === itemId;
  });
  if (!item) return;

  pantryItems = pantryItems.filter(function (p) {
    return p.id !== itemId;
  });
  itemsSavedCount++;

  showToast(`Nice! Marked "${item.name}" as used before going to waste.`);
  renderAll();
}

// ---------------------- 7. SHOPPING LIST ACTIONS ----------------------
function showShopFormError(message) {
  const errorBox = document.getElementById("shoppingFormError");
  errorBox.textContent = message;
  errorBox.classList.remove("hidden");
}

function clearShopFormError() {
  const errorBox = document.getElementById("shoppingFormError");
  errorBox.textContent = "";
  errorBox.classList.add("hidden");
}

function openAddShopForm() {
  resetShopForm();
  document.getElementById("shoppingFormCard").classList.remove("hidden");
  document.getElementById("shopItemName").focus();
}

function closeShopForm() {
  resetShopForm();
  document.getElementById("shoppingFormCard").classList.add("hidden");
}

function resetShopForm() {
  document.getElementById("shoppingForm").reset();
  document.getElementById("editShopItemId").value = "";
  document.getElementById("shopItemQty").value = 1;
  document.getElementById("shoppingFormTitle").textContent = "Add Shopping Item";
  clearShopFormError();
}

function handleShoppingFormSubmit(event) {
  event.preventDefault();
  clearShopFormError();

  const editId = document.getElementById("editShopItemId").value;
  const name = document.getElementById("shopItemName").value.trim();
  const qtyValue = document.getElementById("shopItemQty").value.trim();
  const quantity = Number(qtyValue);
  const unit = document.getElementById("shopItemUnit").value;

  if (!name) {
    showShopFormError("Item name cannot be empty.");
    return;
  }

  if (!qtyValue || isNaN(quantity) || quantity <= 0) {
    showShopFormError("Quantity must be greater than zero.");
    return;
  }

  if (editId) {
    const idNumber = Number(editId);
    const index = shoppingItems.findIndex(function (s) {
      return s.id === idNumber;
    });
    if (index !== -1) {
      shoppingItems[index].name = name;
      shoppingItems[index].quantity = quantity;
      shoppingItems[index].unit = unit;
      showToast(`Updated "${name}" in shopping list.`);
    }
  } else {
    shoppingItems.push({
      id: nextShoppingId++,
      name: name,
      quantity: quantity,
      unit: unit,
      purchased: false
    });
    showToast(`Added "${name}" to your shopping list.`);
  }

  closeShopForm();
  renderShoppingList();
}

function startEditShoppingItem(itemId) {
  const item = shoppingItems.find(function (s) {
    return s.id === itemId;
  });
  if (!item) return;

  clearShopFormError();
  document.getElementById("editShopItemId").value = item.id;
  document.getElementById("shopItemName").value = item.name;
  document.getElementById("shopItemQty").value = item.quantity;
  document.getElementById("shopItemUnit").value = item.unit;

  document.getElementById("shoppingFormTitle").textContent = "Edit Shopping Item";
  document.getElementById("shoppingFormCard").classList.remove("hidden");
  document.getElementById("shoppingFormCard").scrollIntoView({ behavior: "smooth" });
}

function addMissingIngredients(recipeId) {
  const recipe = sampleRecipes.find(function (r) {
    return r.id === recipeId;
  });
  if (!recipe) return;

  const matchInfo = evaluateRecipeMatch(recipe);
  let addedCount = 0;

  matchInfo.missingIngredients.forEach(function (ingName) {
    const alreadyInList = shoppingItems.some(function (sItem) {
      return sItem.name.toLowerCase() === ingName.toLowerCase() && !sItem.purchased;
    });

    if (!alreadyInList) {
      shoppingItems.push({
        id: nextShoppingId++,
        name: ingName,
        quantity: 1,
        unit: "pieces",
        purchased: false
      });
      addedCount++;
    }
  });

  if (addedCount > 0) {
    showToast(`Added ${addedCount} missing ingredient(s) to Shopping List.`);
    renderShoppingList();
  } else {
    showToast("Missing ingredients are already on your shopping list.");
  }
}

function toggleShoppingItem(itemId) {
  const item = shoppingItems.find(function (s) {
    return s.id === itemId;
  });
  if (item) {
    item.purchased = !item.purchased;
    renderShoppingList();
  }
}

function requestDeleteShoppingItem(itemId) {
  const item = shoppingItems.find(function (s) {
    return s.id === itemId;
  });
  if (!item) return;

  pendingDeleteId = itemId;
  pendingDeleteType = "shopping";
  document.getElementById("deleteModalTitle").textContent = "Delete Shopping Item";
  document.getElementById("deleteItemName").textContent = item.name;
  document.getElementById("deleteConfirmModal").classList.remove("hidden");
}

function clearCheckedShoppingItems() {
  const beforeCount = shoppingItems.length;
  shoppingItems = shoppingItems.filter(function (s) {
    return !s.purchased;
  });
  const removed = beforeCount - shoppingItems.length;
  if (removed > 0) {
    showToast(`Cleared ${removed} purchased item(s).`);
  }
  renderShoppingList();
}

// ---------------------- 8. INITIALIZATION & EVENT LISTENERS ----------------------
document.addEventListener("DOMContentLoaded", function () {
  // Display today's formatted date in the top bar
  const todayFormatted = new Date().toLocaleDateString("en-US", {
    weekday: "short",
    month: "short",
    day: "numeric",
    year: "numeric"
  });
  document.getElementById("todayDate").textContent = todayFormatted;

  // Sidebar navigation button listeners
  document.querySelectorAll(".nav-link").forEach(function (btn) {
    btn.addEventListener("click", function () {
      switchSection(btn.dataset.section);
    });
  });

  // Quick navigation buttons inside Dashboard cards
  document.querySelectorAll("[data-goto]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      switchSection(btn.dataset.goto);
      if (btn.dataset.openForm === "true") {
        openAddFoodForm();
      }
    });
  });

  // Mobile sidebar open/close listeners
  document.getElementById("menuToggleBtn").addEventListener("click", openMobileSidebar);
  document.getElementById("closeMenuBtn").addEventListener("click", closeMobileSidebar);
  document.getElementById("sidebarOverlay").addEventListener("click", closeMobileSidebar);

  // My Pantry form, toggle, delete confirmation & filter listeners
  document.getElementById("openAddFormBtn").addEventListener("click", openAddFoodForm);
  document.getElementById("pantryForm").addEventListener("submit", handlePantryFormSubmit);
  document.getElementById("cancelFormBtn").addEventListener("click", closePantryForm);
  document.getElementById("pantrySearch").addEventListener("input", renderPantryTable);
  document.getElementById("pantryCategoryFilter").addEventListener("change", renderPantryTable);
  document.getElementById("cancelDeleteBtn").addEventListener("click", closeDeleteModal);
  document.getElementById("confirmDeleteBtn").addEventListener("click", confirmDeleteItem);

  // Expiry Tracker filter tabs
  document.querySelectorAll("#expiryFilterTabs .tab-btn").forEach(function (btn) {
    btn.addEventListener("click", function () {
      document.querySelectorAll("#expiryFilterTabs .tab-btn").forEach(function (b) {
        b.classList.remove("active");
      });
      btn.classList.add("active");
      currentExpiryFilter = btn.dataset.filter;
      renderExpiryTracker();
    });
  });

  // Recipe Suggestions modal & filter tabs
  document.getElementById("closeRecipeModalBtn").addEventListener("click", closeRecipeModal);
  document.querySelectorAll("#recipeFilterTabs .tab-btn").forEach(function (btn) {
    btn.addEventListener("click", function () {
      document.querySelectorAll("#recipeFilterTabs .tab-btn").forEach(function (b) {
        b.classList.remove("active");
      });
      btn.classList.add("active");
      currentRecipeFilter = btn.dataset.recipeFilter;
      renderRecipes();
    });
  });

  // Shopping List listeners
  document.getElementById("openShopFormBtn").addEventListener("click", openAddShopForm);
  document.getElementById("shoppingForm").addEventListener("submit", handleShoppingFormSubmit);
  document.getElementById("cancelShopFormBtn").addEventListener("click", closeShopForm);
  document.getElementById("clearCheckedBtn").addEventListener("click", clearCheckedShoppingItems);

  // Initial render of all sections with temporary sample data
  renderAll();
});
