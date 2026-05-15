/**
 * Dashboard Logic
 */

document.addEventListener('DOMContentLoaded', async () => {
    await loadDashboardData();
});

async function loadDashboardData() {
    try {
        // 1. Fetch all accounts
        const accounts = await App.fetch('/accounts');
        
        // 2. Update Stats
        const totalBalance = accounts.reduce((sum, acc) => sum + acc.balance, 0);
        document.getElementById('total-balance').textContent = App.formatCurrency(totalBalance);
        document.getElementById('account-count').textContent = accounts.length;

        // 3. Fetch Transactions for all accounts
        let allTransactions = [];
        for (const account of accounts) {
            try {
                const txs = await App.fetch(`/accounts/${account.id}/transactions`);
                // Add account name to each transaction for display
                txs.forEach(t => t.accountHolderName = account.accountHolderName);
                allTransactions = [...allTransactions, ...txs];
            } catch (err) {
                console.error(`Failed to fetch txs for account ${account.id}`, err);
            }
        }

        // Sort by date descending
        allTransactions.sort((a, b) => new Date(b.timestamp || 0) - new Date(a.timestamp || 0));
        
        // Update transaction count stat
        document.getElementById('transaction-count').textContent = allTransactions.length;

        // 4. Render Recent Transactions (Last 5)
        renderRecentTransactions(allTransactions.slice(0, 5));

    } catch (error) {
        console.error('Dashboard load error:', error);
        // Fallback UI if needed
        document.getElementById('recent-transactions-table').innerHTML = `
            <tr>
                <td colspan="5" class="px-6 py-10 text-center text-rose-500">
                    <i data-lucide="alert-triangle" class="w-8 h-8 mx-auto mb-2"></i>
                    <p>Failed to load dashboard data. Please check if the backend is running.</p>
                </td>
            </tr>
        `;
        lucide.createIcons();
    }
}

function renderRecentTransactions(transactions) {
    const tableBody = document.getElementById('recent-transactions-table');
    
    if (transactions.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="5" class="px-6 py-10 text-center text-slate-400">
                    No transactions found.
                </td>
            </tr>
        `;
        return;
    }

    tableBody.innerHTML = transactions.map(tx => {
        const isCredit = tx.transactionType === 'DEPOSIT' || tx.transactionType === 'TRANSFER_IN';
        const amountClass = isCredit ? 'text-emerald-600' : 'text-rose-600';
        const amountPrefix = isCredit ? '+' : '-';
        
        // Map transaction types to user-friendly labels
        const typeLabels = {
            'DEPOSIT': 'Deposit',
            'WITHDRAW': 'Withdrawal',
            'TRANSFER': 'Transfer Out',
            'TRANSFER_IN': 'Transfer In'
        };

        return `
            <tr class="hover:bg-slate-50/50 transition-colors">
                <td class="px-6 py-4">
                    <div class="flex items-center gap-3">
                        <div class="p-2 ${isCredit ? 'bg-emerald-50 text-emerald-600' : 'bg-rose-50 text-rose-600'} rounded-lg">
                            <i data-lucide="${isCredit ? 'arrow-down-left' : 'arrow-up-right'}" class="w-4 h-4"></i>
                        </div>
                        <span class="font-medium text-slate-700">${typeLabels[tx.transactionType] || tx.transactionType}</span>
                    </div>
                </td>
                <td class="px-6 py-4 text-sm text-slate-500">
                    ${tx.accountHolderName || 'Account #' + tx.accountId}
                </td>
                <td class="px-6 py-4 text-sm text-slate-500">
                    ${App.formatDate(tx.timestamp)}
                </td>
                <td class="px-6 py-4 font-semibold ${amountClass}">
                    ${amountPrefix}${App.formatCurrency(tx.amount)}
                </td>
                <td class="px-6 py-4 text-right">
                    <span class="px-2.5 py-1 bg-emerald-100 text-emerald-700 text-[10px] font-bold rounded-full uppercase tracking-wider">Completed</span>
                </td>
            </tr>
        `;
    }).join('');

    lucide.createIcons();
}
