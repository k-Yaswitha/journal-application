// API Configuration
const API_URL = 'http://localhost:8080/JournalApp';

// State
let currentView = 'entries';
let entries = [];
let currentEntryId = null;
let currentMonth = new Date().getMonth();
let currentYear = new Date().getFullYear();

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
});

function initializeApp() {
    setupNavigation();
    setupEditor();
    setupModal();
    setupCalendar();
    setupSearch();
    loadEntries();
    updateCurrentDate();
}

// Navigation
function setupNavigation() {
    const navButtons = document.querySelectorAll('.nav-btn');
    navButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const view = btn.getAttribute('data-view');
            switchView(view);
        });
    });
}

function switchView(view) {
    // Update navigation
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.toggle('active', btn.getAttribute('data-view') === view);
    });
    
    // Update views
    document.querySelectorAll('.view').forEach(v => {
        v.classList.remove('active');
    });
    document.getElementById(`${view}-view`).classList.add('active');
    
    currentView = view;
    
    // Refresh data based on view
    if (view === 'entries') {
        loadEntries();
    } else if (view === 'calendar') {
        renderCalendar();
    }
}

// Editor Functions
function setupEditor() {
    const saveBtn = document.getElementById('save-btn');
    const clearBtn = document.getElementById('clear-btn');
    
    saveBtn.addEventListener('click', saveEntry);
    clearBtn.addEventListener('click', clearEditor);
}

function updateCurrentDate() {
    const dateElement = document.getElementById('current-date');
    const now = new Date();
    const options = { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
    dateElement.textContent = now.toLocaleDateString('en-US', options);
}

async function saveEntry() {
    const title = document.getElementById('entry-title').value.trim();
    const content = document.getElementById('entry-content').value.trim();
    const mood = document.getElementById('entry-mood').value;
    
    if (!title || !content) {
        showNotification('Please fill in both title and content');
        return;
    }
    
    const entry = {
        title,
        content,
        mood,
        date: new Date().toISOString()
    };
    
    if (currentEntryId) {
        entry.id = currentEntryId;
    }
    
    try {
        const url = currentEntryId 
            ? `${API_URL}/api/entries/${currentEntryId}` 
            : `${API_URL}/api/entries`;
        
        const method = currentEntryId ? 'PUT' : 'POST';
        
        const response = await fetch(url, {
            method,
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(entry)
        });
        
        if (response.ok) {
            showNotification(currentEntryId ? 'Entry updated successfully!' : 'Entry saved successfully!');
            clearEditor();
            currentEntryId = null;
            loadEntries();
            switchView('entries');
        } else {
            showNotification('Failed to save entry');
        }
    } catch (error) {
        console.error('Error saving entry:', error);
        showNotification('Error saving entry. Please try again.');
    }
}

function clearEditor() {
    document.getElementById('entry-title').value = '';
    document.getElementById('entry-content').value = '';
    document.getElementById('entry-mood').value = '';
    currentEntryId = null;
}

// Load Entries
async function loadEntries() {
    try {
        const response = await fetch(`${API_URL}/api/entries`);
        
        if (response.ok) {
            entries = await response.json();
            renderEntries(entries);
        } else {
            console.error('Failed to load entries');
            renderEntries([]);
        }
    } catch (error) {
        console.error('Error loading entries:', error);
        renderEntries([]);
    }
}

function renderEntries(entriesToRender) {
    const grid = document.getElementById('entries-grid');
    
    if (entriesToRender.length === 0) {
        grid.innerHTML = '<div class="loading-state">No entries yet. Start writing!</div>';
        return;
    }
    
    grid.innerHTML = entriesToRender.map((entry, index) => {
        const date = new Date(entry.date);
        const formattedDate = date.toLocaleDateString('en-US', { 
            year: 'numeric', 
            month: 'long', 
            day: 'numeric' 
        });
        
        const moodEmoji = getMoodEmoji(entry.mood);
        const preview = entry.content.substring(0, 150) + (entry.content.length > 150 ? '...' : '');
        
        return `
            <div class="entry-card" data-id="${entry.id}" style="animation-delay: ${index * 0.1}s">
                <div class="entry-card-header">
                    <div>
                        <h3 class="entry-card-title">${escapeHtml(entry.title)}</h3>
                        <div class="entry-card-date">${formattedDate}</div>
                    </div>
                    ${moodEmoji ? `<div class="entry-card-mood">${moodEmoji}</div>` : ''}
                </div>
                <p class="entry-card-preview">${escapeHtml(preview)}</p>
            </div>
        `;
    }).join('');
    
    // Add click listeners
    document.querySelectorAll('.entry-card').forEach(card => {
        card.addEventListener('click', () => {
            const id = parseInt(card.getAttribute('data-id'));
            showEntryModal(id);
        });
    });
}

// Modal Functions
function setupModal() {
    const modal = document.getElementById('entry-modal');
    const closeBtn = document.getElementById('modal-close');
    const deleteBtn = document.getElementById('delete-btn');
    const editBtn = document.getElementById('edit-btn');
    
    closeBtn.addEventListener('click', closeModal);
    modal.addEventListener('click', (e) => {
        if (e.target === modal) closeModal();
    });
    
    deleteBtn.addEventListener('click', deleteEntry);
    editBtn.addEventListener('click', editEntry);
}

function showEntryModal(id) {
    const entry = entries.find(e => e.id === id);
    if (!entry) return;
    
    const date = new Date(entry.date);
    const formattedDate = date.toLocaleDateString('en-US', { 
        weekday: 'long',
        year: 'numeric', 
        month: 'long', 
        day: 'numeric' 
    });
    
    document.getElementById('modal-title').textContent = entry.title;
    document.getElementById('modal-date').textContent = formattedDate;
    document.getElementById('modal-mood').textContent = getMoodEmoji(entry.mood);
    document.getElementById('modal-body').textContent = entry.content;
    
    currentEntryId = id;
    document.getElementById('entry-modal').classList.add('active');
}

function closeModal() {
    document.getElementById('entry-modal').classList.remove('active');
}

async function deleteEntry() {
    if (!currentEntryId) return;
    
    if (!confirm('Are you sure you want to delete this entry?')) return;
    
    try {
        const response = await fetch(`${API_URL}/api/entries/${currentEntryId}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            showNotification('Entry deleted successfully');
            closeModal();
            loadEntries();
            currentEntryId = null;
        } else {
            showNotification('Failed to delete entry');
        }
    } catch (error) {
        console.error('Error deleting entry:', error);
        showNotification('Error deleting entry');
    }
}

function editEntry() {
    const entry = entries.find(e => e.id === currentEntryId);
    if (!entry) return;
    
    document.getElementById('entry-title').value = entry.title;
    document.getElementById('entry-content').value = entry.content;
    document.getElementById('entry-mood').value = entry.mood || '';
    
    closeModal();
    switchView('new');
}

// Calendar Functions
function setupCalendar() {
    document.getElementById('prev-month').addEventListener('click', () => {
        currentMonth--;
        if (currentMonth < 0) {
            currentMonth = 11;
            currentYear--;
        }
        renderCalendar();
    });
    
    document.getElementById('next-month').addEventListener('click', () => {
        currentMonth++;
        if (currentMonth > 11) {
            currentMonth = 0;
            currentYear++;
        }
        renderCalendar();
    });
}

function renderCalendar() {
    const monthNames = ['January', 'February', 'March', 'April', 'May', 'June',
        'July', 'August', 'September', 'October', 'November', 'December'];
    
    document.getElementById('calendar-month').textContent = 
        `${monthNames[currentMonth]} ${currentYear}`;
    
    const firstDay = new Date(currentYear, currentMonth, 1).getDay();
    const daysInMonth = new Date(currentYear, currentMonth + 1, 0).getDate();
    const daysInPrevMonth = new Date(currentYear, currentMonth, 0).getDate();
    
    const grid = document.getElementById('calendar-grid');
    let html = '';
    
    // Day headers
    const dayHeaders = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
    dayHeaders.forEach(day => {
        html += `<div class="calendar-day-header">${day}</div>`;
    });
    
    // Previous month days
    for (let i = firstDay - 1; i >= 0; i--) {
        const day = daysInPrevMonth - i;
        html += `<div class="calendar-day other-month">${day}</div>`;
    }
    
    // Current month days
    for (let day = 1; day <= daysInMonth; day++) {
        const hasEntry = checkEntryForDate(currentYear, currentMonth, day);
        const classes = hasEntry ? 'calendar-day has-entry' : 'calendar-day';
        html += `<div class="${classes}" data-date="${currentYear}-${currentMonth}-${day}">${day}</div>`;
    }
    
    // Next month days
    const totalCells = firstDay + daysInMonth;
    const remainingCells = 7 - (totalCells % 7);
    if (remainingCells < 7) {
        for (let day = 1; day <= remainingCells; day++) {
            html += `<div class="calendar-day other-month">${day}</div>`;
        }
    }
    
    grid.innerHTML = html;
    
    // Add click listeners
    document.querySelectorAll('.calendar-day.has-entry').forEach(day => {
        day.addEventListener('click', () => {
            const dateStr = day.getAttribute('data-date');
            const [year, month, dayNum] = dateStr.split('-').map(Number);
            showEntriesForDate(year, month, dayNum);
        });
    });
}

function checkEntryForDate(year, month, day) {
    return entries.some(entry => {
        const entryDate = new Date(entry.date);
        return entryDate.getFullYear() === year &&
               entryDate.getMonth() === month &&
               entryDate.getDate() === day;
    });
}

function showEntriesForDate(year, month, day) {
    const dateEntries = entries.filter(entry => {
        const entryDate = new Date(entry.date);
        return entryDate.getFullYear() === year &&
               entryDate.getMonth() === month &&
               entryDate.getDate() === day;
    });
    
    if (dateEntries.length > 0) {
        showEntryModal(dateEntries[0].id);
    }
}

// Search
function setupSearch() {
    const searchInput = document.getElementById('search-input');
    let searchTimeout;
    
    searchInput.addEventListener('input', (e) => {
        clearTimeout(searchTimeout);
        searchTimeout = setTimeout(() => {
            const query = e.target.value.toLowerCase().trim();
            if (query === '') {
                renderEntries(entries);
            } else {
                const filtered = entries.filter(entry => 
                    entry.title.toLowerCase().includes(query) ||
                    entry.content.toLowerCase().includes(query)
                );
                renderEntries(filtered);
            }
        }, 300);
    });
}

// Utility Functions
function getMoodEmoji(mood) {
    const moodMap = {
        'happy': '😊',
        'peaceful': '😌',
        'thoughtful': '🤔',
        'excited': '🎉',
        'sad': '😢',
        'anxious': '😰',
        'grateful': '🙏'
    };
    return moodMap[mood] || '';
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showNotification(message) {
    const notification = document.getElementById('notification');
    notification.textContent = message;
    notification.classList.add('show');
    
    setTimeout(() => {
        notification.classList.remove('show');
    }, 3000);
}
