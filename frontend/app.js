// ClimateApp Frontend JavaScript

const API_BASE_URL = 'http://localhost:8080';

// Global variables
let products = [];
let currentChart = null;

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    loadProducts();
    setupEventListeners();
});

// Setup event listeners
function setupEventListeners() {
    // Alert form submission
    document.getElementById('alert-form').addEventListener('submit', createAlert);
    
    // Product modal event
    const productModal = document.getElementById('productModal');
    productModal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        const productId = button.getAttribute('data-product-id');
        loadProductDetails(productId);
    });
}

// Load all products
async function loadProducts() {
    try {
        showLoading('products-container');
        
        // Try to fetch from real backend first
        try {
            const response = await fetch(`${API_BASE_URL}/products`);
            if (response.ok) {
                products = await response.json();
                displayProducts(products);
                populateProductSelect(products);
                return;
            }
        } catch (backendError) {
            console.log('Backend not available, using mock data');
        }
        
        // Fallback to mock data if backend is not available
        const mockProducts = [
            {
                id: 1,
                referenceProduit: "CLIM-001",
                source: "tunisianet",
                url: "https://tunisianet.com.tn/climatiseur-1",
                description: "Climatiseur LG 12000 BTU Inverter",
                disponibilite: "EN_STOCK",
                warrantyYears: 2,
                color: "Blanc",
                mainImageUrl: "https://via.placeholder.com/300x200?text=LG+12000+BTU",
                scrapingDate: "2024-01-15T10:30:00"
            },
            {
                id: 2,
                referenceProduit: "CLIM-002",
                source: "mytek",
                url: "https://mytek.tn/climatiseur-2",
                description: "Climatiseur Samsung 18000 BTU",
                disponibilite: "SUR_COMMANDE",
                warrantyYears: 3,
                color: "Noir",
                mainImageUrl: "https://via.placeholder.com/300x200?text=Samsung+18000+BTU",
                scrapingDate: "2024-01-15T11:00:00"
            }
        ];
        
        products = mockProducts;
        displayProducts(products);
        populateProductSelect(products);
        
    } catch (error) {
        console.error('Error loading products:', error);
        showError('products-container', 'Erreur lors du chargement des produits');
    }
}

// Display products in the grid
function displayProducts(products) {
    const container = document.getElementById('products-container');
    
    if (products.length === 0) {
        container.innerHTML = '<div class="col-12"><p class="text-center">Aucun produit trouvé.</p></div>';
        return;
    }
    
    container.innerHTML = products.map(product => `
        <div class="col-md-6 col-lg-4 mb-4">
            <div class="card product-card h-100" data-bs-toggle="modal" data-bs-target="#productModal" data-product-id="${product.id}">
                <div class="position-relative">
                    <img src="${product.mainImageUrl}" class="card-img-top product-image" alt="${product.description}">
                    <span class="badge ${getAvailabilityBadgeClass(product.disponibilite)} availability-badge">
                        ${getAvailabilityText(product.disponibilite)}
                    </span>
                </div>
                <div class="card-body">
                    <h6 class="card-title">${product.description}</h6>
                    <p class="card-text">
                        <small class="text-muted">Source: ${product.source}</small><br>
                        <small class="text-muted">Garantie: ${product.warrantyYears} ans</small><br>
                        <small class="text-muted">Couleur: ${product.color}</small>
                    </p>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="badge bg-primary price-badge">Prix: Voir détails</span>
                        <small class="text-muted">${formatDate(product.scrapingDate)}</small>
                    </div>
                </div>
            </div>
        </div>
    `).join('');
}

// Load product details and price history
async function loadProductDetails(productId) {
    try {
        const product = products.find(p => p.id == productId);
        if (!product) return;
        
        // Mock price history data
        const mockPriceHistory = [
            { recordedAt: "2024-01-01T00:00:00", finalPrice: 1200.00 },
            { recordedAt: "2024-01-05T00:00:00", finalPrice: 1150.00 },
            { recordedAt: "2024-01-10T00:00:00", finalPrice: 1100.00 },
            { recordedAt: "2024-01-15T00:00:00", finalPrice: 1080.00 }
        ];
        
        // Update modal content
        document.getElementById('productModalTitle').textContent = product.description;
        document.getElementById('product-details').innerHTML = `
            <div class="row">
                <div class="col-md-6">
                    <img src="${product.mainImageUrl}" class="img-fluid rounded" alt="${product.description}">
                </div>
                <div class="col-md-6">
                    <div class="characteristics">
                        <h6>Caractéristiques</h6>
                        <div class="row">
                            <div class="col-6"><strong>Source:</strong></div>
                            <div class="col-6">${product.source}</div>
                        </div>
                        <div class="row">
                            <div class="col-6"><strong>Disponibilité:</strong></div>
                            <div class="col-6">${getAvailabilityText(product.disponibilite)}</div>
                        </div>
                        <div class="row">
                            <div class="col-6"><strong>Garantie:</strong></div>
                            <div class="col-6">${product.warrantyYears} ans</div>
                        </div>
                        <div class="row">
                            <div class="col-6"><strong>Couleur:</strong></div>
                            <div class="col-6">${product.color}</div>
                        </div>
                        <div class="row">
                            <div class="col-6"><strong>Prix actuel:</strong></div>
                            <div class="col-6"><span class="badge bg-success">${mockPriceHistory[mockPriceHistory.length-1].finalPrice} TND</span></div>
                        </div>
                    </div>
                    <a href="${product.url}" target="_blank" class="btn btn-primary">Voir sur ${product.source}</a>
                </div>
            </div>
        `;
        
        // Create price chart
        createPriceChart(mockPriceHistory);
        
    } catch (error) {
        console.error('Error loading product details:', error);
        showError('product-details', 'Erreur lors du chargement des détails');
    }
}

// Create price history chart
function createPriceChart(priceHistory) {
    const ctx = document.getElementById('priceChart').getContext('2d');
    
    // Destroy existing chart if it exists
    if (currentChart) {
        currentChart.destroy();
    }
    
    const labels = priceHistory.map(item => formatDate(item.recordedAt));
    const prices = priceHistory.map(item => item.finalPrice);
    
    currentChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Prix (TND)',
                data: prices,
                borderColor: 'rgb(75, 192, 192)',
                backgroundColor: 'rgba(75, 192, 192, 0.2)',
                tension: 0.1
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: false,
                    title: {
                        display: true,
                        text: 'Prix (TND)'
                    }
                },
                x: {
                    title: {
                        display: true,
                        text: 'Date'
                    }
                }
            }
        }
    });
}

// Create price alert
async function createAlert(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const alertData = {
        email: formData.get('email'),
        product: { id: parseInt(formData.get('product-select')) },
        targetPrice: parseFloat(formData.get('target-price'))
    };
    
    try {
        // Envoi réel à l'API backend
        const response = await fetch(`${API_BASE_URL}/alerts`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(alertData)
        });

        if (response.ok) {
            showSuccess('alert-form', 'Alerte créée avec succès!');
            event.target.reset();
        } else {
            // Essayer d'extraire le message d'erreur du backend
            let errorMsg = 'Erreur serveur: ' + response.status;
            try {
                const errorData = await response.json();
                if (errorData && errorData.message) {
                    errorMsg += ' - ' + errorData.message;
                }
            } catch {}
            showError('alert-form', `Erreur lors de la création de l'alerte: ${errorMsg}`);
        }
    } catch (error) {
        console.error('Error creating alert:', error);
        showError('alert-form', `Erreur lors de la création de l'alerte: ${error}`);
    }
}

// Load user alerts
async function loadUserAlerts() {
    const email = document.getElementById('search-email').value;
    if (!email) return;
    
    try {
        // Mock user alerts
        const mockAlerts = [
            {
                id: 1,
                email: email,
                product: { id: 1, description: "Climatiseur LG 12000 BTU Inverter" },
                targetPrice: 1000.00,
                isActive: true,
                createdAt: "2024-01-15T10:00:00"
            }
        ];
        
        displayUserAlerts(mockAlerts);
        
    } catch (error) {
        console.error('Error loading user alerts:', error);
        showError('user-alerts', 'Erreur lors du chargement des alertes');
    }
}

// Display user alerts
function displayUserAlerts(alerts) {
    const container = document.getElementById('user-alerts');
    
    if (alerts.length === 0) {
        container.innerHTML = '<p class="text-center">Aucune alerte trouvée pour cet email.</p>';
        return;
    }
    
    container.innerHTML = alerts.map(alert => `
        <div class="card alert-card mb-3">
            <div class="card-body">
                <h6 class="card-title">${alert.product.description}</h6>
                <p class="card-text">
                    <strong>Prix cible:</strong> ${alert.targetPrice} TND<br>
                    <strong>Statut:</strong> ${alert.isActive ? 'Active' : 'Inactive'}<br>
                    <strong>Créée le:</strong> ${formatDate(alert.createdAt)}
                </p>
            </div>
        </div>
    `).join('');
}

// Populate product select dropdown
function populateProductSelect(products) {
    const select = document.getElementById('product-select');
    select.innerHTML = '<option value="">Sélectionner un produit</option>' +
        products.map(product => `
            <option value="${product.id}">${product.description}</option>
        `).join('');
}

// Utility functions
function getAvailabilityBadgeClass(availability) {
    switch(availability) {
        case 'EN_STOCK': return 'bg-success';
        case 'SUR_COMMANDE': return 'bg-warning';
        case 'EPUISE': return 'bg-danger';
        default: return 'bg-secondary';
    }
}

function getAvailabilityText(availability) {
    switch(availability) {
        case 'EN_STOCK': return 'En Stock';
        case 'SUR_COMMANDE': return 'Sur Commande';
        case 'EPUISE': return 'Épuisé';
        default: return 'Inconnu';
    }
}

function formatDate(dateString) {
    return new Date(dateString).toLocaleDateString('fr-FR');
}

function showLoading(containerId) {
    document.getElementById(containerId).innerHTML = '<div class="loading">Chargement...</div>';
}

function showError(containerId, message) {
    const container = document.getElementById(containerId);
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.textContent = message;
    container.appendChild(errorDiv);
}

function showSuccess(containerId, message) {
    const container = document.getElementById(containerId);
    const successDiv = document.createElement('div');
    successDiv.className = 'success-message';
    successDiv.textContent = message;
    container.appendChild(successDiv);
    
    // Remove success message after 3 seconds
    setTimeout(() => {
        successDiv.remove();
    }, 3000);
}
