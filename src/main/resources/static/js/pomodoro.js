let countdown;
let isRunning = false;

// DOM Elements
const timerDisplay = document.getElementById('timer');
const startBtn = document.getElementById('timerBtn');
const resetBtn = document.getElementById('resetBtn');
const modeLabel = document.querySelector('span.text-brand'); // Selects the "Focus Session" text

// Configuration
const WORK_TIME = 25 * 60;
const BREAK_TIME = 5 * 60;

// Initialize State
let timeLeft = parseInt(localStorage.getItem('pomodoroTime')) || WORK_TIME;
let isWorkMode = localStorage.getItem('pomodoroMode') !== 'break'; 
let savedIsRunning = localStorage.getItem('pomodoroRunning') === 'true';

function updateDisplay() {
    const minutes = Math.floor(timeLeft / 60);
    const seconds = timeLeft % 60;
    timerDisplay.textContent = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    
    // Update the label based on mode
    modeLabel.textContent = isWorkMode ? "Focus Session" : "Break Time";
    
    localStorage.setItem('pomodoroTime', timeLeft);
    localStorage.setItem('pomodoroMode', isWorkMode ? 'work' : 'break');
}

function startTimer() {
    if (isRunning) {
        pauseTimer();
    } else {
        runTimer();
    }
}

function runTimer() {
    isRunning = true;
    localStorage.setItem('pomodoroRunning', 'true');
    startBtn.textContent = 'Pause';
    
    countdown = setInterval(() => {
        if (timeLeft > 0) {
            timeLeft--;
            updateDisplay();
        } else {
            clearInterval(countdown);
            handleSessionEnd();
        }
    }, 1000);
}

function handleSessionEnd() {
    alert(isWorkMode ? "Work session over! Take a break." : "Break over! Back to work.");
    
    // Switch modes
    isWorkMode = !isWorkMode;
    timeLeft = isWorkMode ? WORK_TIME : BREAK_TIME;
    
    localStorage.setItem('pomodoroMode', isWorkMode ? 'work' : 'break');
    localStorage.setItem('pomodoroRunning', 'false');
    
    isRunning = false;
    startBtn.textContent = 'Start ' + (isWorkMode ? 'Work' : 'Break');
    updateDisplay();
}

function pauseTimer() {
    clearInterval(countdown);
    isRunning = false;
    localStorage.setItem('pomodoroRunning', 'false');
    startBtn.textContent = 'Resume';
}

function resetTimer() {
    clearInterval(countdown);
    isRunning = false;
    isWorkMode = true; // Reset to work mode by default
    timeLeft = WORK_TIME;
    
    localStorage.setItem('pomodoroTime', timeLeft);
    localStorage.setItem('pomodoroMode', 'work');
    localStorage.setItem('pomodoroRunning', 'false');
    
    startBtn.textContent = 'Start Timer';
    updateDisplay();
}

startBtn.addEventListener('click', startTimer);
resetBtn.addEventListener('click', resetTimer);

// Auto-resume logic
updateDisplay();
if (savedIsRunning) {
    runTimer();
} else if (timeLeft < (isWorkMode ? WORK_TIME : BREAK_TIME)) {
    startBtn.textContent = 'Resume';
}

// Add this at the top with your other DOM elements
const skipBtn = document.getElementById('skipBtn');

// Add this function to your script
function skipToEnd() {
    // Set time to 3 seconds for quick testing
    timeLeft = 3;
    updateDisplay();
    
    // If the timer isn't running, start it so you can see the transition
    if (!isRunning) {
        runTimer();
    }
}

// Add the event listener at the bottom with the others
skipBtn.addEventListener('click', skipToEnd);