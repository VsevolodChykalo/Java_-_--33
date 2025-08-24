/**
 * Order Management Platform - Main JavaScript File
 * Provides interactive functionality for the web interface
 */

// Global variables
let currentUser = null;
let authToken = localStorage.getItem('jwt');

// DOM Ready
document.addEventListener('DOMContentLoaded', function() {
    console.log('Order Management Platform loaded');
    
    // Initialize components
    initializeNavigation();
    initializeForms();
    initializeAnimations();
    initializeStats();
    
    // Check authentication status
    checkAuthStatus();
});

/**
 * Initialize navigation functionality
 */
function initializeNavigation() {
    // Mobile menu toggle
    const navbarToggler = document.querySelector('.navbar-toggler');
    const navbarCollapse = document.querySelector('.navbar-collapse');
    
    if (navbarToggler && navbarCollapse) {
        navbarToggler.addEventListener('click', function() {
            navbarCollapse.classList.toggle('show');
        });
    }
    
    // Active navigation highlighting
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll('.nav-link');
    
    navLinks.forEach(link => {
        if (link.getAttribute('href') === currentPath) {
            link.classList.add('active');
        }
    });
}

/**
 * Initialize form handling
 */
function initializeForms() {
    // Add Product Form
    const addProductForm = document.getElementById('addProductForm');
    if (addProductForm) {
        addProductForm.addEventListener('submit', handleAddProduct);
    }
    
    // Create Order Form
    const createOrderForm = document.getElementById('createOrderForm');
    if (createOrderForm) {
        createOrderForm.addEventListener('submit', handleCreateOrder);
    }
}

/**
 * Initialize animations and effects
 */
function initializeAnimations() {
    // Smooth scrolling for anchor links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });
    
    // Intersection Observer for fade-in animations
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, observerOptions);
    
    // Observe elements for animation
    document.querySelectorAll('.feature-card, .stat-card, .product-card, .order-card').forEach(el => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        el.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
        observer.observe(el);
    });
}

/**
 * Initialize statistics and counters
 */
function initializeStats() {
    // Animate statistics numbers
    const statNumbers = document.querySelectorAll('.stat-number');
    
    statNumbers.forEach(stat => {
        const finalValue = stat.textContent;
        const isNumeric = !isNaN(parseFloat(finalValue));
        
        if (isNumeric) {
            animateNumber(stat, 0, parseFloat(finalValue), 2000);
        }
    });
}

/**
 * Animate number counting
 */
function animateNumber(element, start, end, duration) {
    const startTime = performance.now();
    
    function updateNumber(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        
        const current = start + (end - start) * easeOutQuart(progress);
        element.textContent = Math.floor(current);
        
        if (progress < 1) {
            requestAnimationFrame(updateNumber);
        }
    }
    
    requestAnimationFrame(updateNumber);
}

/**
 * Easing function for smooth animation
 */
function easeOutQuart(t) {
    return 1 - Math.pow(1 - t, 4);
}

/**
 * Handle Add Product form submission
 */
function handleAddProduct(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const productData = {
        name: formData.get('productName') || document.getElementById('productName').value,
        price: parseFloat(formData.get('productPrice') || document.getElementById('productPrice').value),
        stock: parseInt(formData.get('productStock') || document.getElementById('productStock').value),
        description: formData.get('productDescription') || document.getElementById('productDescription').value
    };
    
    // Validate data
    if (!productData.name || !productData.price || !productData.stock) {
        showNotification('Будь ласка, заповніть всі обов\'язкові поля', 'error');
        return;
    }
    
    // Show success message (in real app, this would call API)
    showNotification('Товар успішно додано!', 'success');
    event.target.reset();
    
    // Update stats
    updateProductStats();
}

/**
 * Handle Create Order form submission
 */
function handleCreateOrder(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const orderData = {
        customerName: formData.get('customerName') || document.getElementById('customerName').value,
        customerEmail: formData.get('customerEmail') || document.getElementById('customerEmail').value,
        productId: formData.get('productSelect') || document.getElementById('productSelect').value,
        quantity: parseInt(formData.get('quantity') || document.getElementById('quantity').value),
        notes: formData.get('orderNotes') || document.getElementById('orderNotes').value
    };
    
    // Validate data
    if (!orderData.customerName || !orderData.customerEmail || !orderData.productId || !orderData.quantity) {
        showNotification('Будь ласка, заповніть всі обов\'язкові поля', 'error');
        return;
    }
    
    // Show success message (in real app, this would call API)
    showNotification('Замовлення успішно створено!', 'success');
    event.target.reset();
    
    // Update stats
    updateOrderStats();
}

/**
 * Show notification message
 */
function showNotification(message, type = 'info') {
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.innerHTML = `
        <div class="notification-content">
            <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'error' ? 'exclamation-circle' : 'info-circle'}"></i>
            <span>${message}</span>
        </div>
    `;
    
    // Add styles
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${type === 'success' ? '#10b981' : type === 'error' ? '#ef4444' : '#6366f1'};
        color: white;
        padding: 1rem 1.5rem;
        border-radius: 10px;
        box-shadow: 0 4px 20px rgba(0,0,0,0.15);
        z-index: 9999;
        transform: translateX(100%);
        transition: transform 0.3s ease;
        max-width: 400px;
    `;
    
    // Add to page
    document.body.appendChild(notification);
    
    // Animate in
    setTimeout(() => {
        notification.style.transform = 'translateX(0)';
    }, 100);
    
    // Remove after delay
    setTimeout(() => {
        notification.style.transform = 'translateX(100%)';
        setTimeout(() => {
            document.body.removeChild(notification);
        }, 300);
    }, 3000);
}

/**
 * Update product statistics
 */
function updateProductStats() {
    const productStats = document.querySelectorAll('.stats-card .stat-number');
    if (productStats.length > 0) {
        const currentCount = parseInt(productStats[0].textContent);
        productStats[0].textContent = currentCount + 1;
    }
}

/**
 * Update order statistics
 */
function updateOrderStats() {
    const orderStats = document.querySelectorAll('.stats-card .stat-number');
    if (orderStats.length > 1) {
        const currentCount = parseInt(orderStats[1].textContent);
        orderStats[1].textContent = currentCount + 1;
    }
}

/**
 * Check authentication status
 */
function checkAuthStatus() {
    if (authToken) {
        // In real app, validate token with server
        console.log('User is authenticated');
        updateUIForAuthenticatedUser();
    } else {
        console.log('User is not authenticated');
        updateUIForUnauthenticatedUser();
    }
}

/**
 * Update UI for authenticated user
 */
function updateUIForAuthenticatedUser() {
    // Add user-specific elements
    const navbar = document.querySelector('.navbar-nav');
    if (navbar) {
        const userMenu = document.createElement('li');
        userMenu.className = 'nav-item dropdown';
        userMenu.innerHTML = `
            <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown">
                <i class="fas fa-user me-1"></i>Профіль
            </a>
            <ul class="dropdown-menu">
                <li><a class="dropdown-item" href="#"><i class="fas fa-cog me-2"></i>Налаштування</a></li>
                <li><a class="dropdown-item" href="#"><i class="fas fa-sign-out-alt me-2"></i>Вийти</a></li>
            </ul>
        `;
        navbar.appendChild(userMenu);
    }
}

/**
 * Update UI for unauthenticated user
 */
function updateUIForUnauthenticatedUser() {
    // Add login/register buttons
    const navbar = document.querySelector('.navbar-nav');
    if (navbar) {
        const authButtons = document.createElement('li');
        authButtons.className = 'nav-item';
        authButtons.innerHTML = `
            <a class="nav-link" href="/api/auth/login">
                <i class="fas fa-sign-in-alt me-1"></i>Увійти
            </a>
        `;
        navbar.appendChild(authButtons);
    }
}

/**
 * Filter orders by status
 */
function filterOrders(status) {
    const orderCards = document.querySelectorAll('.order-card');
    
    orderCards.forEach(card => {
        if (status === 'all') {
            card.style.display = 'block';
        } else {
            const orderStatus = card.querySelector('.order-status');
            if (orderStatus && orderStatus.textContent.toLowerCase().includes(status)) {
                card.style.display = 'block';
            } else {
                card.style.display = 'none';
            }
        }
    });
}

/**
 * Search products
 */
function searchProducts(query) {
    const productCards = document.querySelectorAll('.product-card');
    const searchTerm = query.toLowerCase();
    
    productCards.forEach(card => {
        const productName = card.querySelector('.card-title').textContent.toLowerCase();
        const productDesc = card.querySelector('.text-muted').textContent.toLowerCase();
        
        if (productName.includes(searchTerm) || productDesc.includes(searchTerm)) {
            card.style.display = 'block';
        } else {
            card.style.display = 'none';
        }
    });
}

/**
 * Export data functions
 */
function exportProducts() {
    // In real app, this would generate and download CSV/Excel
    showNotification('Експорт товарів розпочнеться...', 'info');
}

function exportOrders() {
    // In real app, this would generate and download CSV/Excel
    showNotification('Експорт замовлень розпочнеться...', 'info');
}

// Global functions for use in HTML
window.filterOrders = filterOrders;
window.searchProducts = searchProducts;
window.exportProducts = exportProducts;
window.exportOrders = exportOrders;
