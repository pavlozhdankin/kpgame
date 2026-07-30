// Tetravex – main game logic (AJAX, Drag & Drop, Timer, Sounds, Confetti)
const Game = (() => {
    'use strict';

    // ─── State ────────────────────────────────────────────────────────────────
    let draggedIndex = null;
    let timerInterval = null;
    let serverStartTime = 0;
    let fieldSize = 2;
    let isSolved = false;
    let audioCtx = null;

    // ─── Audio ────────────────────────────────────────────────────────────────
    function getAudioCtx() {
        if (!audioCtx) {
            audioCtx = new (window.AudioContext || window.webkitAudioContext)();
        }
        return audioCtx;
    }

    function playSound(type) {
        try {
            const ctx = getAudioCtx();
            if (type === 'win') {
                [523, 659, 784, 1047].forEach((freq, i) => {
                    const osc = ctx.createOscillator();
                    const gain = ctx.createGain();
                    osc.connect(gain);
                    gain.connect(ctx.destination);
                    const t = ctx.currentTime + i * 0.15;
                    osc.frequency.setValueAtTime(freq, t);
                    gain.gain.setValueAtTime(0.3, t);
                    gain.gain.exponentialRampToValueAtTime(0.001, t + 0.3);
                    osc.start(t);
                    osc.stop(t + 0.3);
                });
                return;
            }
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.connect(gain);
            gain.connect(ctx.destination);
            if (type === 'place') {
                osc.frequency.setValueAtTime(440, ctx.currentTime);
                osc.frequency.exponentialRampToValueAtTime(880, ctx.currentTime + 0.1);
                gain.gain.setValueAtTime(0.25, ctx.currentTime);
                gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.15);
                osc.start(ctx.currentTime);
                osc.stop(ctx.currentTime + 0.15);
            } else if (type === 'remove') {
                osc.frequency.setValueAtTime(300, ctx.currentTime);
                osc.frequency.exponentialRampToValueAtTime(150, ctx.currentTime + 0.1);
                gain.gain.setValueAtTime(0.2, ctx.currentTime);
                gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.15);
                osc.start(ctx.currentTime);
                osc.stop(ctx.currentTime + 0.15);
            } else if (type === 'error') {
                osc.type = 'sawtooth';
                osc.frequency.setValueAtTime(200, ctx.currentTime);
                gain.gain.setValueAtTime(0.15, ctx.currentTime);
                gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.2);
                osc.start(ctx.currentTime);
                osc.stop(ctx.currentTime + 0.2);
            }
        } catch (_) {
            // Audio not available – silently ignore
        }
    }

    // ─── Timer & Live Score ───────────────────────────────────────────────────
    function startTimer() {
        const gameData = document.getElementById('game-data');
        if (!gameData) return;
        serverStartTime = parseInt(gameData.dataset.startTime, 10);
        fieldSize = parseInt(gameData.dataset.fieldSize, 10);
        isSolved = gameData.dataset.solved === 'true';

        updateTimerDisplay();
        updateLiveScore();

        if (!isSolved) {
            timerInterval = setInterval(() => {
                updateTimerDisplay();
                updateLiveScore();
            }, 1000);
        }
    }

    function updateTimerDisplay() {
        const elapsed = Math.floor((Date.now() - serverStartTime) / 1000);
        const mins = Math.floor(elapsed / 60).toString().padStart(2, '0');
        const secs = (elapsed % 60).toString().padStart(2, '0');
        const el = document.getElementById('timer');
        if (!el) return;
        el.textContent = `${mins}:${secs}`;
        // Red flash when score is getting very low
        const score = Math.max(10, fieldSize * fieldSize * 100 - elapsed * 2);
        el.classList.toggle('timer-danger', score <= 20 && !isSolved);
    }

    function updateLiveScore() {
        if (isSolved) return;
        const elapsed = Math.floor((Date.now() - serverStartTime) / 1000);
        const score = Math.max(10, fieldSize * fieldSize * 100 - elapsed * 2);
        const el = document.getElementById('live-score');
        if (el) el.textContent = score;
    }

    // ─── Field update ─────────────────────────────────────────────────────────
    function updateField(html) {
        const el = document.getElementById('game-field');
        if (el) el.innerHTML = html;
    }

    // ─── Win celebration ──────────────────────────────────────────────────────
    function onWin(score) {
        isSolved = true;
        clearInterval(timerInterval);

        const el = document.getElementById('live-score');
        if (el) el.textContent = score;

        const banner = document.getElementById('win-banner');
        if (banner) banner.style.display = '';

        playSound('win');
        launchConfetti();

        // Reload leaderboard after a short delay so the new score appears
        setTimeout(() => location.reload(), 3500);
    }

    // ─── Confetti ─────────────────────────────────────────────────────────────
    function launchConfetti() {
        const container = document.getElementById('confetti-container');
        if (!container) return;
        const colors = ['#ff6b6b', '#ffd740', '#69f0ae', '#4fc3f7', '#ce93d8', '#ff9800', '#ffffff'];
        for (let i = 0; i < 120; i++) {
            setTimeout(() => {
                const piece = document.createElement('div');
                piece.className = 'confetti-piece';
                piece.style.left = Math.random() * 100 + 'vw';
                piece.style.backgroundColor = colors[Math.floor(Math.random() * colors.length)];
                piece.style.animationDuration = (Math.random() * 2 + 1.5) + 's';
                piece.style.animationDelay = '0s';
                piece.style.width = (Math.random() * 8 + 6) + 'px';
                piece.style.height = (Math.random() * 8 + 6) + 'px';
                piece.style.borderRadius = Math.random() > 0.5 ? '50%' : '2px';
                container.appendChild(piece);
                setTimeout(() => piece.remove(), 4000);
            }, i * 25);
        }
    }

    // ─── Drag & Drop ──────────────────────────────────────────────────────────
    function dragStart(event) {
        draggedIndex = parseInt(event.currentTarget.dataset.index, 10);
        event.currentTarget.classList.add('dragging');
        event.dataTransfer.effectAllowed = 'move';
        event.dataTransfer.setData('text/plain', String(draggedIndex));
    }

    function allowDrop(event) {
        event.preventDefault();
        event.currentTarget.classList.add('drag-over');
        return false;
    }

    function dragLeave(event) {
        event.currentTarget.classList.remove('drag-over');
    }

    function drop(event) {
        event.preventDefault();
        const cell = event.currentTarget;
        cell.classList.remove('drag-over');

        const row = parseInt(cell.dataset.row, 10);
        const col = parseInt(cell.dataset.col, 10);

        if (draggedIndex !== null && !isNaN(row) && !isNaN(col)) {
            placeTile(draggedIndex, row, col);
        }
        draggedIndex = null;
    }

    // ─── AJAX: Place tile ─────────────────────────────────────────────────────
    function placeTile(index, row, col) {
        fetch('/tetravex/place', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ index, row, col })
        })
        .then(r => r.json())
        .then(data => {
            if (data.success) {
                updateField(data.fieldHtml);
                playSound('place');
                if (data.solved) {
                    onWin(data.score);
                }
            } else {
                playSound('error');
            }
        })
        .catch(err => console.error('Place error:', err));
    }

    // ─── AJAX: Remove tile ────────────────────────────────────────────────────
    function removeTile(row, col) {
        fetch('/tetravex/remove', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ row, col })
        })
        .then(r => r.json())
        .then(data => {
            if (data.success) {
                updateField(data.fieldHtml);
                playSound('remove');
            }
        })
        .catch(err => console.error('Remove error:', err));
    }

    // ─── AJAX: Rating ─────────────────────────────────────────────────────────
    function setRating(value) {
        fetch('/tetravex/rating', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'value=' + encodeURIComponent(value)
        })
        .then(r => r.json())
        .then(data => {
            if (data.success) {
                const avgEl = document.getElementById('avg-rating');
                if (avgEl) avgEl.textContent = data.averageRating;

                document.querySelectorAll('#rating-stars .rating-btn').forEach((btn, i) => {
                    btn.classList.toggle('active', (i + 1) === data.playerRating);
                });

                playSound('place');
            }
        })
        .catch(err => console.error('Rating error:', err));
    }

    // ─── AJAX: Comment ────────────────────────────────────────────────────────
    function submitComment(event) {
        event.preventDefault();
        const input = document.getElementById('comment-input');
        const comment = input ? input.value.trim() : '';
        if (!comment) return false;

        fetch('/tetravex/comment', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'comment=' + encodeURIComponent(comment)
        })
        .then(r => r.json())
        .then(data => {
            if (data.success) {
                const list = document.getElementById('comment-list');
                if (list) {
                    const li = document.createElement('li');
                    li.innerHTML = `<small>${escapeHtml(data.player)}</small>: <span>${escapeHtml(data.comment)}</span>`;
                    list.insertBefore(li, list.firstChild);
                }
                if (input) input.value = '';
            }
        })
        .catch(err => console.error('Comment error:', err));

        return false;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────
    function escapeHtml(text) {
        return String(text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    // ─── Init ─────────────────────────────────────────────────────────────────
    function init() {
        startTimer();

        // Clean up drag-over styling on any dragend
        document.addEventListener('dragend', () => {
            document.querySelectorAll('.inventory-item').forEach(el => el.classList.remove('dragging'));
            document.querySelectorAll('.grid-cell').forEach(el => el.classList.remove('drag-over'));
            draggedIndex = null;
        });
    }

    // ─── Public API ───────────────────────────────────────────────────────────
    return {
        init,
        dragStart,
        allowDrop,
        dragLeave,
        drop,
        removeTile,
        setRating,
        submitComment
    };
})();

document.addEventListener('DOMContentLoaded', Game.init);
