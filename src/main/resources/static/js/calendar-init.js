document.addEventListener('DOMContentLoaded', function () {
    const calendarEl = document.getElementById('calendar');
    if (!calendarEl) return;

    const calendar = new FullCalendar.Calendar(calendarEl, {
        initialView: 'dayGridMonth',
        locale: 'tr',
        height: 'auto',
        headerToolbar: {
            left: 'prev,next today',
            center: 'title',
            right: 'dayGridMonth,timeGridWeek,timeGridDay'
        },
        events: '/events/api/list',
        buttonText: {
            today: 'Bugün',
            month: 'Ay',
            week: 'Hafta',
            day: 'Gün',
            list: 'Liste'
        },
        eventClick: function (info) {
            window.location.href = '/events/' + info.event.id;
        },
        selectable: true,
        select: function (info) {
            let start = info.startStr;
            let end = info.endStr;
            window.location.href = '/events/new?start=' + encodeURIComponent(start) + '&end=' + encodeURIComponent(end);
        },
        eventMouseEnter: function (info) {
            info.el.style.opacity = '0.85';
            info.el.style.transform = 'scale(1.02)';
            info.el.style.transition = 'all 0.15s ease';
        },
        eventMouseLeave: function (info) {
            info.el.style.opacity = '1';
            info.el.style.transform = 'scale(1)';
        },
        loading: function (isLoading) {
            const loader = document.getElementById('calendarLoader');
            if (loader) loader.style.display = isLoading ? 'flex' : 'none';
        },
        eventDidMount: function (info) {
            // Tooltip icin title ekle
            info.el.title = info.event.title;
        }
    });

    calendar.render();

    // Kategori filtre checkbox'lari
    const filterCheckboxes = document.querySelectorAll('.category-filter-checkbox');
    filterCheckboxes.forEach(function (cb) {
        cb.addEventListener('change', function () {
            const activeCategories = Array.from(filterCheckboxes)
                .filter(c => c.checked)
                .map(c => c.dataset.category);

            calendar.getEvents().forEach(function (event) {
                const cat = event.extendedProps.categoryName || '';
                if (activeCategories.length === 0 || activeCategories.includes(cat)) {
                    event.setProp('display', 'auto');
                } else {
                    event.setProp('display', 'none');
                }
            });
        });
    });
});
