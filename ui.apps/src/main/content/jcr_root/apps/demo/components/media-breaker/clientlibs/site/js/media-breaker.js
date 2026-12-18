(function () {
    "use strict";

    /**
     * Initializes the video modal behaviour for a single Media Breaker component.
     */
    function initMediaBreaker(breaker) {
        // 1. Grab the required elements inside this Media Breaker instance
        const playBtn = breaker.querySelector(".cmp-media-breaker__play-btn");
        const modal = breaker.querySelector(".cmp-media-breaker__modal");
        const closeBtn = breaker.querySelector(".cmp-media-breaker__modal-close");
        const backdrop = breaker.querySelector(".cmp-media-breaker__modal-backdrop");

        // Exit early if this instance is an image (no play button or modal rendered)
        if (!playBtn || !modal) {
            return; 
        }

        // 2. Opens the modal and starts playing the video
        const openModal = () => {
            modal.removeAttribute("hidden");
            const videoEl = modal.querySelector("video");
            if (videoEl) {
                videoEl.play().catch(() => {
                    // Ignore autoplay restrictions if the browser blocks it
                });
            }
        };

        // 3. Hides the modal, pauses the video, and resets it to the beginning
        const closeModal = () => {
            modal.setAttribute("hidden", "");
            const videoEl = modal.querySelector("video");
            if (videoEl) {
                videoEl.pause();
                videoEl.currentTime = 0;
            }
        };

        // 4. Attach click listeners for play, close button, and dark backdrop
        playBtn.addEventListener("click", openModal);
        if (closeBtn) closeBtn.addEventListener("click", closeModal);
        if (backdrop) backdrop.addEventListener("click", closeModal);

        // 5. Allow closing the modal using the Escape key
        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && !modal.hasAttribute("hidden")) {
                closeModal();
            }
        });
    }

    // Run once the page DOM is ready, targeting every Media Breaker on the page
    document.addEventListener("DOMContentLoaded", () => {
        document.querySelectorAll(".cmp-media-breaker").forEach(initMediaBreaker);
    });
})();