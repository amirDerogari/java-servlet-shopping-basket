import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/Basket")
public class BasketServlet extends HttpServlet {

    private ShoppingBasket basket;

    @Override
    public void init() {

        // Exactly one shopping basket object is created on the server.
        basket = new ShoppingBasket("My Shopping Basket");
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        doPost(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        String task = request.getParameter("task");
        String action = request.getParameter("action");

        if (action != null) {
            processAction(request, out, action);
        } else if (task != null) {
            showTaskPage(out, task);
        } else {
            showTaskSelection(out);
        }
    }

    /*
     * First page:
     * The user selects one of the four available tasks.
     */
    private void showTaskSelection(PrintWriter out) {

        printPageStart(out, "Shopping Basket");

        out.println("<h1>" + escapeHtml(basket.getName()) + "</h1>");
        out.println("<h2>Select a task</h2>");

        printSelectionForm(out);

        printPageEnd(out);
    }

    /*
     * Creates the task-selection form.
     */
    private void printSelectionForm(PrintWriter out) {

        out.println("<form action=\"Basket\" method=\"post\">");

        out.println(
                "<input type=\"radio\" name=\"task\" "
                        + "value=\"search\" required>"
                        + " Search for a shopping item<br>"
        );

        out.println(
                "<input type=\"radio\" name=\"task\" "
                        + "value=\"add\">"
                        + " Add a new shopping item<br>"
        );

        out.println(
                "<input type=\"radio\" name=\"task\" "
                        + "value=\"show\">"
                        + " Show all shopping items<br>"
        );

        out.println(
                "<input type=\"radio\" name=\"task\" "
                        + "value=\"change\">"
                        + " Change the quantity of an item<br><br>"
        );

        out.println("<input type=\"submit\" value=\"Continue\">");

        out.println("</form>");
    }

    /*
     * Displays the correct page for the selected task.
     */
    private void showTaskPage(PrintWriter out, String task) {

        switch (task) {

            case "search":
                showSearchForm(out);
                break;

            case "add":
                showAddForm(out);
                break;

            case "show":
                showAllItems(out);
                break;

            case "change":
                showChangeQuantityForm(out);
                break;

            default:
                showMessage(out, "Unknown task.");
                break;
        }
    }

    /*
     * Form for searching for an item.
     */
    private void showSearchForm(PrintWriter out) {

        printPageStart(out, "Search Item");

        out.println("<h1>Search for an item</h1>");

        out.println("<form action=\"Basket\" method=\"post\">");

        out.println("Item name: ");

        out.println(
                "<input type=\"text\" "
                        + "name=\"itemName\" required>"
        );

        out.println("<br><br>");

        out.println(
                "<input type=\"hidden\" "
                        + "name=\"action\" "
                        + "value=\"processSearch\">"
        );

        out.println("<input type=\"submit\" value=\"Search\">");

        out.println("</form>");

        printPageEnd(out);
    }

    /*
     * Form for adding a new item.
     */
    private void showAddForm(PrintWriter out) {

        printPageStart(out, "Add Item");

        out.println("<h1>Add a new item</h1>");

        out.println("<form action=\"Basket\" method=\"post\">");

        out.println("Item name: ");

        out.println(
                "<input type=\"text\" "
                        + "name=\"itemName\" required>"
        );

        out.println("<br><br>");

        out.println("Price: ");

        out.println(
                "<input type=\"number\" "
                        + "name=\"price\" "
                        + "step=\"0.01\" "
                        + "min=\"0\" required>"
        );

        out.println("<br><br>");

        out.println("Quantity: ");

        out.println(
                "<input type=\"number\" "
                        + "name=\"quantity\" "
                        + "min=\"0\" required>"
        );

        out.println("<br><br>");

        out.println(
                "<input type=\"hidden\" "
                        + "name=\"action\" "
                        + "value=\"processAdd\">"
        );

        out.println("<input type=\"submit\" value=\"Add item\">");

        out.println("</form>");

        printPageEnd(out);
    }

    /*
     * Form for changing the quantity of an existing item.
     */
    private void showChangeQuantityForm(PrintWriter out) {

        printPageStart(out, "Change Quantity");

        out.println("<h1>Change the quantity</h1>");

        out.println("<form action=\"Basket\" method=\"post\">");

        out.println("Item name: ");

        out.println(
                "<input type=\"text\" "
                        + "name=\"itemName\" required>"
        );

        out.println("<br><br>");

        out.println("New quantity: ");

        out.println(
                "<input type=\"number\" "
                        + "name=\"quantity\" "
                        + "min=\"0\" required>"
        );

        out.println("<br><br>");

        out.println(
                "<input type=\"hidden\" "
                        + "name=\"action\" "
                        + "value=\"processChange\">"
        );

        out.println(
                "<input type=\"submit\" "
                        + "value=\"Change quantity\">"
        );

        out.println("</form>");

        printPageEnd(out);
    }

    /*
     * Executes the submitted operation.
     */
    private void processAction(
            HttpServletRequest request,
            PrintWriter out,
            String action) {

        switch (action) {

            case "processSearch":
                processSearch(request, out);
                break;

            case "processAdd":
                processAdd(request, out);
                break;

            case "processChange":
                processChangeQuantity(request, out);
                break;

            default:
                showMessage(out, "Unknown action.");
                break;
        }
    }

    /*
     * Searches for an item by its name.
     */
    private void processSearch(
            HttpServletRequest request,
            PrintWriter out) {

        String itemName = request.getParameter("itemName");

        ShoppingItem item = basket.searchItem(itemName);

        printPageStart(out, "Search Result");

        out.println("<h1>Search result</h1>");

        if (item == null) {

            out.println(
                    "<p>No item with the name <strong>"
                            + escapeHtml(itemName)
                            + "</strong> was found.</p>"
            );

        } else {

            printItem(out, item);
        }

        printTaskSelection(out);

        printPageEnd(out);
    }

    /*
     * Adds a new item to the shopping basket.
     */
    private void processAdd(
            HttpServletRequest request,
            PrintWriter out) {

        String itemName = request.getParameter("itemName");

        printPageStart(out, "Add Result");

        out.println("<h1>Add result</h1>");

        try {

            double price = Double.parseDouble(
                    request.getParameter("price")
            );

            int quantity = Integer.parseInt(
                    request.getParameter("quantity")
            );

            if (itemName == null || itemName.trim().isEmpty()) {

                out.println("<p>The item name cannot be empty.</p>");

            } else if (price < 0 || quantity < 0) {

                out.println(
                        "<p>Price and quantity cannot be negative.</p>"
                );

            } else {

                boolean added = basket.addItem(
                        itemName.trim(),
                        price,
                        quantity
                );

                if (added) {

                    out.println(
                            "<p>The item <strong>"
                                    + escapeHtml(itemName)
                                    + "</strong> was added successfully.</p>"
                    );

                } else {

                    out.println(
                            "<p>An item with the name <strong>"
                                    + escapeHtml(itemName)
                                    + "</strong> already exists.</p>"
                    );
                }
            }

        } catch (NumberFormatException exception) {

            out.println("<p>Price or quantity is invalid.</p>");
        }

        printTaskSelection(out);

        printPageEnd(out);
    }

    /*
     * Changes the quantity of an existing item.
     */
    private void processChangeQuantity(
            HttpServletRequest request,
            PrintWriter out) {

        String itemName = request.getParameter("itemName");

        printPageStart(out, "Change Result");

        out.println("<h1>Change quantity result</h1>");

        try {

            int quantity = Integer.parseInt(
                    request.getParameter("quantity")
            );

            ShoppingItem item = basket.searchItem(itemName);

            if (item == null) {

                out.println(
                        "<p>No item with the name <strong>"
                                + escapeHtml(itemName)
                                + "</strong> was found.</p>"
                );

            } else if (quantity < 0) {

                out.println(
                        "<p>The quantity cannot be negative.</p>"
                );

            } else {

                item.setQuantity(quantity);

                out.println(
                        "<p>The quantity of <strong>"
                                + escapeHtml(item.getName())
                                + "</strong> was changed to "
                                + item.getQuantity()
                                + ".</p>"
                );
            }

        } catch (NumberFormatException exception) {

            out.println("<p>The quantity is invalid.</p>");
        }

        printTaskSelection(out);

        printPageEnd(out);
    }

    /*
     * Displays all shopping items.
     */
    private void showAllItems(PrintWriter out) {

        printPageStart(out, "All Items");

        out.println("<h1>All shopping items</h1>");

        if (basket.getAllItems().isEmpty()) {

            out.println("<p>The shopping basket is empty.</p>");

        } else {

            out.println("<table border=\"1\">");

            out.println(
                    "<tr>"
                            + "<th>Name</th>"
                            + "<th>Price</th>"
                            + "<th>Quantity</th>"
                            + "</tr>"
            );

            for (ShoppingItem item : basket.getAllItems()) {

                out.println("<tr>");

                out.println(
                        "<td>"
                                + escapeHtml(item.getName())
                                + "</td>"
                );

                out.println(
                        "<td>"
                                + item.getPrice()
                                + "</td>"
                );

                out.println(
                        "<td>"
                                + item.getQuantity()
                                + "</td>"
                );

                out.println("</tr>");
            }

            out.println("</table>");
        }

        printTaskSelection(out);

        printPageEnd(out);
    }

    /*
     * Displays one shopping item in a table.
     */
    private void printItem(
            PrintWriter out,
            ShoppingItem item) {

        out.println("<table border=\"1\">");

        out.println(
                "<tr>"
                        + "<th>Name</th>"
                        + "<th>Price</th>"
                        + "<th>Quantity</th>"
                        + "</tr>"
        );

        out.println("<tr>");

        out.println(
                "<td>"
                        + escapeHtml(item.getName())
                        + "</td>"
        );

        out.println(
                "<td>"
                        + item.getPrice()
                        + "</td>"
        );

        out.println(
                "<td>"
                        + item.getQuantity()
                        + "</td>"
        );

        out.println("</tr>");

        out.println("</table>");
    }

    /*
     * Displays the task selection again on the result page.
     */
    private void printTaskSelection(PrintWriter out) {

        out.println("<hr>");
        out.println("<h2>Select another task</h2>");

        printSelectionForm(out);
    }

    /*
     * Displays a simple message page.
     */
    private void showMessage(
            PrintWriter out,
            String message) {

        printPageStart(out, "Message");

        out.println(
                "<p>"
                        + escapeHtml(message)
                        + "</p>"
        );

        printTaskSelection(out);

        printPageEnd(out);
    }

    /*
     * Starts an HTML page.
     */
    private void printPageStart(
            PrintWriter out,
            String title) {

        out.println("<!DOCTYPE html>");
        out.println("<html>");

        out.println("<head>");
        out.println("<meta charset=\"UTF-8\">");

        out.println(
                "<title>"
                        + escapeHtml(title)
                        + "</title>"
        );

        out.println("</head>");

        out.println("<body>");
    }

    /*
     * Ends an HTML page.
     */
    private void printPageEnd(PrintWriter out) {

        out.println("</body>");
        out.println("</html>");
    }

    /*
     * Prevents user input from being interpreted as HTML.
     */
    private String escapeHtml(String text) {

        if (text == null) {
            return "";
        }

        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}