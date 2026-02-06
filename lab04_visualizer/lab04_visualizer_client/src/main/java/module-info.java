module lab04.visualizer.client {
    requires java.net.http;
    requires com.google.gson;
    requires static lombok;
    
    exports ovh.ramus.model;
    exports ovh.ramus.api;
    exports ovh.ramus.service;
    exports ovh.ramus.util;
    
    // Open model package to Gson for reflection (allows Gson to access private fields)
    opens ovh.ramus.model to com.google.gson;
}
