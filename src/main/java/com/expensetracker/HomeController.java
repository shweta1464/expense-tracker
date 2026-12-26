package com.expensetracker;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;

    public HomeController(UserRepository userRepository,
                          ExpenseRepository expenseRepository,
                          IncomeRepository incomeRepository,
                          BudgetRepository budgetRepository) {

        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.budgetRepository = budgetRepository;
    }

    // Get logged-in user
    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    // Home Page
    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    // Login Page
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Register Page
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // Register User
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        if (userRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "register";
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);

        userRepository.save(user);

        return "redirect:/login";
    }

    // Login User
    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session) {

        User user = userRepository.findByEmail(email);

        if (user == null || !user.getPassword().equals(password)) {
            model.addAttribute("error", "Invalid email or password!");
            return "login";
        }

        session.setAttribute("loggedInUser", user);

        return "redirect:/dashboard";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        List<Expense> expenses = expenseRepository.findByUser(user);
        List<Income> incomes = incomeRepository.findByUser(user);

        double totalExpenses = 0;
        double totalIncome = 0;

        for (Expense expense : expenses) {
            totalExpenses += expense.getAmount();
        }

        for (Income income : incomes) {
            totalIncome += income.getAmount();
        }

        double totalBalance = totalIncome - totalExpenses;

        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalBalance", totalBalance);

        // Monthly Summary
        String currentMonth = YearMonth.now().toString();

        double monthlyExpenses = 0;
        double monthlyIncome = 0;

        for (Expense expense : expenses) {
            if (expense.getDate() != null &&
                expense.getDate().startsWith(currentMonth)) {

                monthlyExpenses += expense.getAmount();
            }
        }

        for (Income income : incomes) {
            if (income.getDate() != null &&
                income.getDate().startsWith(currentMonth)) {

                monthlyIncome += income.getAmount();
            }
        }

        double monthlyBalance = monthlyIncome - monthlyExpenses;

        model.addAttribute("monthlyIncome", monthlyIncome);
        model.addAttribute("monthlyExpenses", monthlyExpenses);
        model.addAttribute("monthlyBalance", monthlyBalance);

        // Category Summary
        model.addAttribute("categoryExpenses",
                getCategoryExpenses(expenses));

        // User-wise Budget
        Budget budget = budgetRepository.findByUser(user)
                .stream()
                .findFirst()
                .orElse(null);

        double budgetAmount = 0;

        if (budget != null) {
            budgetAmount = budget.getAmount();
        }

        String budgetMessage = "";

        if (budgetAmount > 0) {

            if (monthlyExpenses >= budgetAmount) {
                budgetMessage =
                        "Alert! Your monthly budget has been exceeded.";

            } else if (monthlyExpenses >= budgetAmount * 0.8) {
                budgetMessage =
                        "Warning! You have used 80% of your monthly budget.";

            } else {
                budgetMessage =
                        "You are within your monthly budget.";
            }
        }

        model.addAttribute("budgetAmount", budgetAmount);
        model.addAttribute("budgetMessage", budgetMessage);

        return "dashboard";
    }

    // Category-wise Expense Calculation
    private Map<String, Double> getCategoryExpenses(
            List<Expense> expenses) {

        Map<String, Double> categoryExpenses = new HashMap<>();

        for (Expense expense : expenses) {

            String category = expense.getCategory();

            if (category != null && !category.isEmpty()) {

                double currentAmount =
                        categoryExpenses.getOrDefault(category, 0.0);

                categoryExpenses.put(
                        category,
                        currentAmount + expense.getAmount()
                );
            }
        }

        return categoryExpenses;
    }

    // Analysis Page
    @GetMapping("/analysis")
    public String analysis(Model model, HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        List<Expense> expenses = expenseRepository.findByUser(user);

        Map<String, Double> categoryExpenses =
                getCategoryExpenses(expenses);

        model.addAttribute("categoryExpenses", categoryExpenses);

        Map<String, Integer> categoryWidths = new HashMap<>();

        double maxAmount = 0;

        for (double amount : categoryExpenses.values()) {
            if (amount > maxAmount) {
                maxAmount = amount;
            }
        }

        for (String category : categoryExpenses.keySet()) {

            int width = 0;

            if (maxAmount > 0) {
                width = (int) Math.round(
                        categoryExpenses.get(category) / maxAmount * 100
                );
            }

            categoryWidths.put(category, width);
        }

        model.addAttribute("categoryWidths", categoryWidths);

        return "analysis";
    }

    // Add Expense Page
    @GetMapping("/add-expense")
    public String addExpense(HttpSession session) {

        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        return "add-expense";
    }

    // Save Expense
    @PostMapping("/add-expense")
    public String saveExpense(
            @RequestParam String title,
            @RequestParam double amount,
            @RequestParam String category,
            @RequestParam String date,
            @RequestParam(required = false) String description,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Expense expense = new Expense();

        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(date);
        expense.setDescription(description);
        expense.setUser(user);

        expenseRepository.save(expense);

        return "redirect:/dashboard";
    }

    // Add Income Page
    @GetMapping("/add-income")
    public String addIncome(HttpSession session) {

        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        return "add-income";
    }

    // Save Income
    @PostMapping("/add-income")
    public String saveIncome(
            @RequestParam String title,
            @RequestParam double amount,
            @RequestParam String category,
            @RequestParam String date,
            @RequestParam(required = false) String description,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Income income = new Income();

        income.setTitle(title);
        income.setAmount(amount);
        income.setCategory(category);
        income.setDate(date);
        income.setDescription(description);
        income.setUser(user);

        incomeRepository.save(income);

        return "redirect:/dashboard";
    }

    // View Expenses
    @GetMapping("/expenses")
    public String viewExpenses(Model model, HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("expenses",
                expenseRepository.findByUser(user));

        return "expenses";
    }

    // Delete Expense
    @PostMapping("/delete-expense")
    public String deleteExpense(
            @RequestParam int id,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Expense expense = expenseRepository.findById(id)
                .orElse(null);

        if (expense != null && expense.getUser() != null &&
            expense.getUser().getId() == user.getId()) {

            expenseRepository.delete(expense);
        }

        return "redirect:/expenses";
    }

    // Edit Expense
    @GetMapping("/edit-expense")
    public String editExpense(
            @RequestParam int id,
            Model model,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Expense expense = expenseRepository.findById(id)
                .orElse(null);

        if (expense == null || expense.getUser() == null ||
            expense.getUser().getId() != user.getId()) {

            return "redirect:/expenses";
        }

        model.addAttribute("expense", expense);

        return "edit-expense";
    }

    // Update Expense
    @PostMapping("/update-expense")
    public String updateExpense(
            @RequestParam int id,
            @RequestParam String title,
            @RequestParam double amount,
            @RequestParam String category,
            @RequestParam String date,
            @RequestParam(required = false) String description,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Expense expense = expenseRepository.findById(id)
                .orElse(null);

        if (expense == null || expense.getUser() == null ||
            expense.getUser().getId() != user.getId()) {

            return "redirect:/expenses";
        }

        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(date);
        expense.setDescription(description);

        expenseRepository.save(expense);

        return "redirect:/expenses";
    }

    // Open Budget Page
    @GetMapping("/budget")
    public String budgetPage(Model model, HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        Budget budget = budgetRepository.findByUser(user)
                .stream()
                .findFirst()
                .orElse(null);

        if (budget != null) {
            model.addAttribute("currentBudget",
                    budget.getAmount());
        }

        return "budget";
    }

    // Save Monthly Budget
    @PostMapping("/budget")
    public String saveBudget(
            @RequestParam double amount,
            HttpSession session) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        if (amount <= 0) {
            return "redirect:/budget";
        }

        Budget budget = budgetRepository.findByUser(user)
                .stream()
                .findFirst()
                .orElse(new Budget());

        budget.setAmount(amount);
        budget.setUser(user);

        budgetRepository.save(budget);

        return "redirect:/dashboard";
    }
     @GetMapping("/forgot-password")
public String forgotPasswordPage() {
    return "forgot-password";
}
}