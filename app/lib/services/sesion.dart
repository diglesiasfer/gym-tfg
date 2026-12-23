import 'package:shared_preferences/shared_preferences.dart';

/// Cabeceras de las peticiones que necesitan haber iniciado sesión.
Future<Map<String, String>> cabecerasApi() async {
  final prefs = await SharedPreferences.getInstance();
  return {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer ${prefs.getString('jwt_token') ?? ''}',
  };
}

/// Borra la sesión guardada, por ejemplo cuando ha caducado.
Future<void> cerrarSesion() async {
  final prefs = await SharedPreferences.getInstance();
  for (final clave in ['jwt_token', 'user_role', 'user_id', 'tiene_entrenador']) {
    await prefs.remove(clave);
  }
}
