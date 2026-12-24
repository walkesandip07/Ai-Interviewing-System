let currentStep = 0;
let activeQuestions = [];
let isRecording = false;
let mediaRecorder;
let audioChunks = [];
let recognition;
let availableVoices = [];

// Load voices as soon as the browser becomes ready
function loadVoices() {
    if ('speechSynthesis' in window) {
        availableVoices = window.speechSynthesis.getVoices();
    }
}

loadVoices();
if ('speechSynthesis' in window) {
    window.speechSynthesis.onvoiceschanged = loadVoices;
}

// 1. Fetch Fresh Shuffled Questions From Backend on Session Start
async function startConversation() {
    const domain = document.getElementById('practiceMode').value;
    currentStep = 0;

    document.getElementById('evaluationResult').style.display = 'none';
    document.getElementById('userTranscribedText').innerText = "Your spoken reply will appear here...";

    try {
        const response = await fetch(`http://localhost:8080/api/communication/questions?domain=${domain}&count=5`);
        activeQuestions = await response.json();

        if (!activeQuestions || activeQuestions.length === 0) {
            alert("No questions found for the selected domain.");
            return;
        }

        document.getElementById('recordBtn').disabled = false;
        speakAIResponse(activeQuestions[0]);
    } catch (err) {
        console.error("Error fetching questions:", err);
        alert("Could not load questions from backend server.");
    }
}

// 2. Multi-Turn Progress Engine
async function submitAndContinue() {
    const userText = document.getElementById('userTranscribedText').innerText;

    if (!userText || userText.includes("Your spoken reply will appear here")) {
        alert("Please record your voice reply before advancing!");
        return;
    }

    currentStep++;

    if (currentStep < activeQuestions.length) {
        const transitions = [
            "Good response! Moving to the next question: ",
            "Thank you. Following up on that: ",
            "Great explanation! Next question: "
        ];

        const transition = transitions[Math.floor(Math.random() * transitions.length)];
        const nextPrompt = transition + activeQuestions[currentStep];

        document.getElementById('userTranscribedText').innerText = "Your spoken reply will appear here...";
        document.getElementById('evaluationResult').style.display = 'none';

        speakAIResponse(nextPrompt);
    } else {
        const wrapUpText = "Thank you Sandip! You have successfully completed this practice round.";
        speakAIResponse(wrapUpText);

        document.getElementById('recordBtn').disabled = true;
        document.getElementById('recordingStatus').innerText = "Session complete!";
    }
}

// 3. Clear Speech Output with Browser Audio Fix
function speakAIResponse(text) {
    if (!('speechSynthesis' in window)) {
        alert("Text-to-speech is not supported in this browser.");
        return;
    }

    // Always display text on screen first
    const speechElement = document.getElementById('aiSpeechText');
    if (speechElement) {
        speechElement.innerText = text;
    }

    // Cancel any active speech or queue
    window.speechSynthesis.cancel();

    const doSpeak = () => {
        window.speechSynthesis.cancel();

        const utterance = new SpeechSynthesisUtterance(text);
        utterance.rate = 0.88;
        utterance.pitch = 1.0;
        utterance.volume = 1.0;

        // Fetch voices if empty
        if (availableVoices.length === 0) {
            availableVoices = window.speechSynthesis.getVoices();
        }

        // Voice preference cascade
        let selectedVoice = availableVoices.find(v =>
            (v.name.includes('Google') || v.name.includes('Natural') || v.name.includes('Aria') || v.name.includes('Online'))
            && v.lang.startsWith('en')
        );

        if (!selectedVoice) {
            selectedVoice = availableVoices.find(v => v.lang.startsWith('en'));
        }

        if (selectedVoice) {
            utterance.voice = selectedVoice;
        }

        window.speechSynthesis.speak(utterance);
    };

    // If voices are not yet loaded, wait for them to load before speaking
    if (availableVoices.length === 0) {
        window.speechSynthesis.onvoiceschanged = () => {
            loadVoices();
            doSpeak();
        };
    } else {
        // Small timeout ensures speechSynthesis state resets completely in Chrome
        setTimeout(doSpeak, 50);
    }
}

// 4. Voice Recording Setup
if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    recognition = new SpeechRecognition();
    recognition.continuous = true;
    recognition.interimResults = false;
    recognition.lang = 'en-US';

    recognition.onresult = (event) => {
        const transcript = event.results[event.results.length - 1][0].transcript;
        document.getElementById('userTranscribedText').innerText = transcript;
    };
}

async function toggleRecording() {
    const recordBtn = document.getElementById('recordBtn');
    const status = document.getElementById('recordingStatus');

    if (!isRecording) {
        try {
            const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
            mediaRecorder = new MediaRecorder(stream);
            audioChunks = [];

            mediaRecorder.ondataavailable = (e) => audioChunks.push(e.data);
            mediaRecorder.onstop = () => {
                const audioBlob = new Blob(audioChunks, { type: 'audio/wav' });
                const playbackEl = document.getElementById('audioPlayback');
                if (playbackEl) {
                    playbackEl.src = URL.createObjectURL(audioBlob);
                }
            };

            mediaRecorder.start();
            if (recognition) recognition.start();

            isRecording = true;
            recordBtn.innerText = "⏹️ Stop Recording";
            status.innerText = "Listening to your response...";
            status.className = "ms-3 text-danger fw-bold";
        } catch (err) {
            alert("Microphone access denied or not supported.");
        }
    } else {
        if (mediaRecorder && mediaRecorder.state !== 'inactive') {
            mediaRecorder.stop();
        }
        if (recognition) recognition.stop();

        isRecording = false;
        recordBtn.innerText = "🔴 Start Recording Reply";
        status.innerText = "Response captured!";
        status.className = "ms-3 text-success fw-bold";
    }
}

// 5. Evaluate Feedback Engine
async function evaluateAnswer() {
    const userText = document.getElementById('userTranscribedText').innerText;
    const mode = document.getElementById('practiceMode').value;
    const evalDiv = document.getElementById('evaluationResult');

    if (!userText || userText.includes("Your spoken reply will appear here")) {
        alert("Please record your answer first!");
        return;
    }

    evalDiv.style.display = 'block';
    evalDiv.innerHTML = `<span class="text-info fw-bold">Evaluating fluency, keywords, and pacing...</span>`;

    try {
        const response = await fetch('http://localhost:8080/api/communication/evaluate', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ domain: mode, transcript: userText })
        });

        const result = await response.json();

        evalDiv.innerHTML = `
            <h5 class="text-primary border-bottom pb-2">Speech Evaluation Breakdown</h5>
            <p class="mb-1"><strong>Overall Score:</strong> <span class="badge bg-success fs-6">${result.clarityScore} / 10</span></p>
            <p class="mb-1"><strong>Fluency & Fillers:</strong> ${result.grammarFeedback}</p>
            <p class="mb-0"><strong>Domain Terminology:</strong> ${result.technicalFeedback}</p>
        `;
    } catch (error) {
        console.error("Evaluation Error:", error);
        evalDiv.innerHTML = `<span class="text-danger fw-bold">Evaluation server error. Make sure Spring Boot is active.</span>`;
    }
}