module it.alessandrobugatti.batteri {
    requires javafx.controls;

    exports main;
    opens main to javafx.graphics;
}
