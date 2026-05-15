/**
 * Accounts Page Logic
 */

document.addEventListener('DOMContentLoaded', async () => {
    await loadAccounts();

    const form = document.getElementById('create-account-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(form);
        const data = {
            accountHolderName: formData.get('accountHolderName'),
            balance: parseFloat(formData.get('balance'))
        };

        App.setLoading('submit-btn', true);
        try {
            await App.fetch('/accounts', {
                method: 'POST',
                body: JSON.stringify(data)
            });
            App.showToast('Account created successfully!', 'success');
            toggleModal('create-account-modal', false);
            form.reset();
            await loadAccounts();
        } catch (error) {
            console.error(error);
        } finally {
            App.setLoading('submit-btn', false);
        }
    });
});

async function loadAccounts() {
    const grid = document.getElementById('accounts-grid');
    
    try {
        const accounts = await App.fetch('/accounts');
        
        if (accounts.length === 0) {
            grid.innerHTML = `
                <div class="col-span-full py-20 text-center">
                    <div class="p-4 bg-indigo-50 text-indigo-600 rounded-full w-16 h-16 flex items-center justify-center mx-auto mb-4">
                        <i data-lucide="info" class="w-8 h-8"></i>
                    </div>
                    <h3 class="text-lg font-bold text-slate-900">No accounts yet</h3>
                    <p class="text-slate-500 mb-6">Create your first account to start banking.</p>
                    <button onclick="toggleModal('create-account-modal', true)" class="btn-primary">Create Account</button>
                </div>
            `;
            lucide.createIcons();
            return;
        }

        grid.innerHTML = accounts.map(acc => `
            <div class="glass-card p-6 rounded-3xl group hover:shadow-2xl hover:shadow-indigo-100 transition-all duration-300">
                <div class="flex justify-between items-start mb-6">
                    <div class="p-3 bg-indigo-50 text-indigo-600 rounded-2xl">
                        <i data-lucide="wallet" class="w-6 h-6"></i>
                    </div>
                    <div class="flex gap-2">
                         <a href="deposit.html?id=${acc.id}" class="p-2 text-slate-400 hover:text-emerald-600 hover:bg-emerald-50 rounded-lg transition-colors" title="Deposit">
                            <i data-lucide="arrow-down-circle" class="w-5 h-5"></i>
                        </a>
                         <a href="withdraw.html?id=${acc.id}" class="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition-colors" title="Withdraw">
                            <i data-lucide="arrow-up-circle" class="w-5 h-5"></i>
                        </a>
                    </div>
                </div>
                <div>
                    <p class="text-xs text-slate-400 font-bold uppercase tracking-widest mb-1">Account Holder</p>
                    <h3 class="text-xl font-bold text-slate-900 mb-4">${acc.accountHolderName}</h3>
                    <div class="bg-slate-50 p-4 rounded-2xl">
                        <p class="text-xs text-slate-500 mb-1">Available Balance</p>
                        <p class="text-2xl font-bold text-indigo-600">${App.formatCurrency(acc.balance)}</p>
                    </div>
                </div>
                <div class="mt-6 pt-6 border-t border-slate-100 flex justify-between items-center text-xs text-slate-400">
                    <span>ID: ${acc.id}</span>
                    <a href="transactions.html?id=${acc.id}" class="font-semibold text-indigo-600 hover:underline">View History</a>
                </div>
            </div>
        `).join('');

        lucide.createIcons();
    } catch (error) {
        grid.innerHTML = `<p class="col-span-full text-center text-rose-500">Failed to load accounts.</p>`;
    }
}
