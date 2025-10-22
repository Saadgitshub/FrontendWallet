import 'dart:convert';
import '../models/wallet.dart';
import 'api_service.dart';

class WalletService {
  final ApiService _api = ApiService();

  Future<List<Wallet>> listWallets() async {
    final res = await _api.get('/wallets');
    if (res.statusCode == 200) {
      final list = (jsonDecode(res.body) as List)
          .map((e) => Wallet.fromJson(e as Map<String, dynamic>))
          .toList();
      return list;
    }
    throw Exception('Failed to load wallets');
  }

  Future<Wallet> createWallet(String currency) async {
    final res = await _api.post('/wallets', {'currency': currency});
    if (res.statusCode == 200) {
      return Wallet.fromJson(jsonDecode(res.body) as Map<String, dynamic>);
    }
    throw Exception('Failed to create wallet');
  }

  Future<Map<String, dynamic>> send(
      {required String currency,
      required int toWalletId,
      required String amount}) async {
    final res = await _api.post('/wallets/send', {
      'currency': currency,
      'toWalletId': toWalletId,
      'amount': amount,
    });
    if (res.statusCode == 200) {
      return jsonDecode(res.body) as Map<String, dynamic>;
    }
    throw Exception('Failed to send');
  }
}
