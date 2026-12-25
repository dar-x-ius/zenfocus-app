/* page_transitions.js */
document.addEventListener("DOMContentLoaded", () => {
    // Reveal the page
    document.body.classList.add("page-loaded");

    // Intercept links moving between login and registration
    const transitionLinks = document.querySelectorAll('a[href*="registration"], a[href*="login"]');

    transitionLinks.forEach(link => {
        link.addEventListener("click", (e) => {
            // Check if it's a normal left click without modifier keys
            if (e.button === 0 && !e.ctrlKey && !e.shiftKey && !e.metaKey) {
                e.preventDefault();
                const targetUrl = link.href;

                document.body.classList.add("fade-out");

                setTimeout(() => {
                    window.location.href = targetUrl;
                }, 400);
            }
        });
    });
});