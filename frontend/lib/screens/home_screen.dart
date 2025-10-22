import 'package:flutter/material.dart';
import '../models/wallet.dart';
import '../services/wallet_service.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final _walletService = WalletService();
  late Future<List<Wallet>> _future;

  @override
  void initState() {
    super.initState();
    _future = _walletService.listWallets();
  }

  void _refresh() {
    setState(() {
      _future = _walletService.listWallets();
    });
  }

  void _createWallet() async {
    final currency = await showDialog<String>(
      context: context,
      builder: (ctx) {
        String selected = 'USD';
        return AlertDialog(
          title: const Text('Create Wallet'),
          content: DropdownButton<String>(
            value: selected,
            items: const [
              DropdownMenuItem(value: 'USD', child: Text('USD')),
              DropdownMenuItem(value: 'EUR', child: Text('EUR')),
              DropdownMenuItem(value: 'BTC', child: Text('BTC')),
            ],
            onChanged: (v) { selected = v ?? 'USD'; },
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
            ElevatedButton(onPressed: () => Navigator.pop(ctx, selected), child: const Text('Create')),
          ],
        );
      },
    );
    if (currency != null) {
      await _walletService.createWallet(currency);
      _refresh();
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Wallets'), actions: [
        IconButton(onPressed: _refresh, icon: const Icon(Icons.refresh)),
      ]),
      floatingActionButton: FloatingActionButton(
        onPressed: _createWallet,
        child: const Icon(Icons.add),
      ),
      body: FutureBuilder<List<Wallet>>(
        future: _future,
        builder: (context, snapshot) {
          if (snapshot.connectionState != ConnectionState.done) {
            return const Center(child: CircularProgressIndicator());
          }
          if (snapshot.hasError) {
            return Center(child: Text('Error: ${snapshot.error}'));
          }
          final wallets = snapshot.data ?? [];
          if (wallets.isEmpty) {
            return const Center(child: Text('No wallets yet. Tap + to add.'));
          }
          return ListView.builder(
            itemCount: wallets.length,
            itemBuilder: (_, i) {
              final w = wallets[i];
              return ListTile(
                title: Text('${w.currency}'),
                subtitle: Text('Balance: ${w.balance}'),
              );
            },
          );
        },
      ),
    );
  }
}
