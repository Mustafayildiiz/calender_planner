document.addEventListener('DOMContentLoaded', function () {
    // Hatırlatıcı kontrol aralığı (1 dakikada bir kontrol eder)
    const CHECK_INTERVAL = 60000;
    
    // Daha önce bildirim gösterilmiş etkinliklerin ID'lerini tutarız ki sürekli uyarı çıkmasın
    const notifiedEventIds = new Set();

    function checkReminders() {
        // Events API'sinden tüm etkinlikleri çek
        fetch('/events/api/list')
            .then(response => response.json())
            .then(events => {
                const now = new Date();
                
                events.forEach(event => {
                    const extendedProps = event.extendedProps || {};
                    const reminders = extendedProps.reminders || [];
                    
                    if (reminders.length > 0) {
                        const eventStart = new Date(event.start);
                        
                        reminders.forEach(reminder => {
                            const remindBeforeMinutes = reminder.remindBeforeMinutes;
                            
                            // Etkinlik saatinden reminder süresi kadar önceki zamanı bul
                            const reminderTime = new Date(eventStart.getTime() - (remindBeforeMinutes * 60000));
                            
                            // Eğer şu anki zaman, reminderTime'ı geçmişse ve henüz bildirim gösterilmediyse
                            // ve etkinlik saati de henüz geçmediyse (yani çok eski bir etkinlik değilse)
                            if (now >= reminderTime && now <= eventStart && !notifiedEventIds.has(event.id)) {
                                showReminderToast(event.title, remindBeforeMinutes);
                                notifiedEventIds.add(event.id);
                            }
                        });
                    }
                });
            })
            .catch(err => console.error("Hatirlaticilar kontrol edilemedi:", err));
    }

    function formatTimeMessage(totalMinutes) {
        if (totalMinutes === 0) return "Şu an başlıyor!";
        if (totalMinutes < 60) return totalMinutes + " dakika sonra başlayacak.";
        
        const days = Math.floor(totalMinutes / 1440);
        const hours = Math.floor((totalMinutes % 1440) / 60);
        const mins = totalMinutes % 60;
        
        let parts = [];
        if (days > 0) parts.push(days + " gün");
        if (hours > 0) parts.push(hours + " saat");
        if (mins > 0) parts.push(mins + " dakika");
        
        return parts.join(" ") + " sonra başlayacak.";
    }

    function showReminderToast(title, minutesBefore) {
        let message = formatTimeMessage(minutesBefore);
        
        const toastHtml = `
            <div class="toast-container position-fixed bottom-0 end-0 p-3" style="z-index: 1055;">
                <div class="toast align-items-center text-bg-primary border-0" role="alert" aria-live="assertive" aria-atomic="true">
                    <div class="d-flex">
                        <div class="toast-body">
                            <strong>⏰ Yaklaşan Etkinlik:</strong> ${title}<br>
                            ${message}
                        </div>
                        <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
                    </div>
                </div>
            </div>
        `;
        
        document.body.insertAdjacentHTML('beforeend', toastHtml);
        const toastElement = document.body.lastElementChild.querySelector('.toast');
        const toast = new bootstrap.Toast(toastElement, { autohide: false });
        toast.show();
        
        // Ses çal
        playNotificationSound();
    }

    function playNotificationSound() {
        try {
            const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
            const oscillator = audioCtx.createOscillator();
            const gainNode = audioCtx.createGain();
            
            oscillator.type = 'sine';
            oscillator.frequency.setValueAtTime(880, audioCtx.currentTime); // A5
            gainNode.gain.setValueAtTime(0.1, audioCtx.currentTime);
            
            oscillator.connect(gainNode);
            gainNode.connect(audioCtx.destination);
            
            oscillator.start();
            
            gainNode.gain.exponentialRampToValueAtTime(0.00001, audioCtx.currentTime + 0.5);
            oscillator.stop(audioCtx.currentTime + 0.5);
        } catch (e) {
            console.log("Ses çalınamadı.");
        }
    }

    // İlk kontrol
    checkReminders();
    
    // Periyodik kontrol
    setInterval(checkReminders, CHECK_INTERVAL);

    // Test butonu için
    window.testReminder = function() {
        showReminderToast("Test Etkinliği", 10);
    };
});
