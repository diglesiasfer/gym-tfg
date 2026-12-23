import 'dart:convert';
import 'package:http/http.dart' as http;
import '../models/alimento.dart';
import 'api_constants.dart';
import 'sesion.dart';

class NutricionService {
  /// La búsqueda con IA la hace el servidor, para que su clave no viaje en la app.
  Future<List<Alimento>> buscarAlimentos(String consulta) async {
    final response = await http.post(
      Uri.parse('${ApiConstants.nutricion}/buscar'),
      headers: await cabecerasApi(),
      body: jsonEncode({'consulta': consulta}),
    );
    if (response.statusCode != 200) {
      throw Exception('El buscador no está disponible (${response.statusCode})');
    }
    final List<dynamic> datos = jsonDecode(utf8.decode(response.bodyBytes));
    return datos.map((item) => Alimento.fromJson(item)).toList();
  }
}
