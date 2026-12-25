/**
 * Pomodoro Timer and Checklist Logic
 * This file handles the timer state and UI updates for the productivity dashboard.
 */

let minutes = 25;
let seconds = 0;
let timerInterval = null;

// DOM Elements
const timerDisplay = document.getElementById('timer');
const timerBtn = document.getElementById('timerBtn');
const resetBtn = document.getElementById('resetBtn');

/**
 * Formats and updates the timer text in the dashboard.
 */
function updateDisplay() {
    if (timerDisplay) {
        timerDisplay.textContent = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    }
}

/**
 * Starts or pauses the Pomodoro timer.
 */
function toggleTimer() {
    if (timerInterval) {
        pauseTimer();
    } else {
        startTimer();
    }
}

function startTimer() {
    timerBtn.textContent = 'Pause Timer';
    timerBtn.classList.replace('bg-brand', 'bg-brandDark');
    
    timerInterval = setInterval(() => {
        if (seconds === 0) {
            if (minutes === 0) {
                handleSessionComplete();
                return;
            }
            minutes--;
            seconds = 59;
        } else {
            seconds--;
        }
        updateDisplay();
    }, 1000);
}

function pauseTimer() {
    clearInterval(timerInterval);
    timerInterval = null;
    timerBtn.textContent = 'Start Timer';
    timerBtn.classList.replace('bg-brandDark', 'bg-brand');
}

function resetTimer() {
    pauseTimer();
    minutes = 25;
    seconds = 0;
    updateDisplay();
}

/**
 * Logic to execute when the countdown hits zero.
 */
function handleSessionComplete() {
    clearInterval(timerInterval);
    timerInterval = null;
    timerBtn.textContent = 'Start Timer';
    timerBtn.classList.replace('bg-brandDark', 'bg-brand');
    
    // Potential for a custom modal or sound notification
    console.log("Pomodoro session completed.");
}

/**
 * Example function for task toggling via AJAX.
 * This would be called by the checklist items.
 */
async function toggleTask(taskId) {
    try {
        const response = await fetch(`/tasks/toggle/${taskId}`, {
            method: 'POST'
        });
        if (response.ok) {
            // Refresh page or update UI manually
            window.location.reload();
        }
    } catch (error) {
        console.error('Error toggling task:', error);
    }
}

// Event Listeners
if (timerBtn) timerBtn.addEventListener('click', toggleTimer);
if (resetBtn) resetBtn.addEventListener('click', resetTimer);

// Initial Display
updateDisplay();