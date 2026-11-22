package view;

/** Lets a view ask the application to switch screens without knowing how it is done. */
public interface Navigator {
    void showLogin();

    void showDashboard();
}
