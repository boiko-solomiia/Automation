package ua.kma.lab1boiko;

import java.io.*;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet(name = "computerDetailsServlet", value = "/computer-details-servlet")
public class ComputerDetailsServlet extends HttpServlet {
    private String osName;
    private String osVersion;
    private String osArch;
    private int availableProcessors;

    public void init() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        osName = osBean.getName();
        osVersion = osBean.getVersion();
        osArch = osBean.getArch();
        availableProcessors = Runtime.getRuntime().availableProcessors();
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");

        Runtime runtime = Runtime.getRuntime();

        long totalMemory = runtime.totalMemory() / 1024 / 1024;
        long freeMemory = runtime.freeMemory() / 1024 / 1024;
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory() / 1024 / 1024;

        PrintWriter out = response.getWriter();

        out.println("<html><body>");
        out.println("<h1>Computer Details</h1>");

        out.println("<h2>Operating System</h2>");
        out.println("<p>OS Name: " + osName + "</p>");
        out.println("<p>OS Version: " + osVersion + "</p>");
        out.println("<p>Architecture: " + osArch + "</p>");

        out.println("<h2>CPU</h2>");
        out.println("<p>Available processors: " + availableProcessors + "</p>");

        out.println("<h2>RAM / JVM Memory</h2>");
        out.println("<p>Used memory: " + usedMemory + " MB</p>");
        out.println("<p>Free memory: " + freeMemory + " MB</p>");
        out.println("<p>Total memory: " + totalMemory + " MB</p>");
        out.println("<p>Max memory: " + maxMemory + " MB</p>");

        out.println("<h2>Java</h2>");
        out.println("<p>Java version: " + System.getProperty("java.version") + "</p>");

        out.println("</body></html>");
    }

    public void destroy() {
    }
}