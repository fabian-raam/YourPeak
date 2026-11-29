"""Exclusiones alimentarias y sugerencias: validación en Django y reenvío a Spring."""
import json
from unittest.mock import patch

from django.test import TestCase, override_settings

ACTIVO = {"idUsuario": 7, "rol": "CLIENTE", "estado": "ACTIVO"}


@override_settings(SPRING_INTERNAL_API_KEY="test-internal")
@patch("cuentas.api._spring_request", return_value=ACTIVO)
@patch("nutricion.api._spring_request")
class ExclusionesTests(TestCase):
    def setUp(self):
        session = self.client.session
        session["id_usuario"] = 7
        session.save()

    def test_agrega_una_alergia(self, spring, _):
        spring.return_value = {"idExclusion": 1, "nombre": "Maní", "tipo": "ALERGIA"}
        response = self.client.post("/api/web/cliente/nutricion/exclusiones/",
                                    json.dumps({"nombre": "  Maní ", "tipo": "ALERGIA"}), content_type="application/json")
        self.assertEqual(response.status_code, 201)
        self.assertEqual(spring.call_args.kwargs["payload"], {"nombre": "Maní", "tipo": "ALERGIA"})
        self.assertEqual(spring.call_args.kwargs["headers"]["X-Client-User-Id"], "7")

    def test_rechaza_tipos_desconocidos(self, spring, _):
        response = self.client.post("/api/web/cliente/nutricion/exclusiones/",
                                    json.dumps({"nombre": "Maní", "tipo": "OTRO"}), content_type="application/json")
        self.assertEqual(response.status_code, 400)
        spring.assert_not_called()

    def test_elimina_una_exclusion(self, spring, _):
        spring.return_value = None
        response = self.client.delete("/api/web/cliente/nutricion/exclusiones/4/")
        self.assertEqual(response.status_code, 204)
        self.assertEqual(spring.call_args.args[0], "/api/cliente/nutricion/exclusiones/4")

    def test_sugerencias_usan_un_tiempo_de_espera_mayor(self, spring, _):
        spring.return_value = {"fuente": "IA", "opciones": []}
        response = self.client.post("/api/web/cliente/nutricion/sugerencias/",
                                    json.dumps({"momento": "CENA"}), content_type="application/json")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(spring.call_args.kwargs["payload"], {"momento": "CENA"})
        self.assertEqual(spring.call_args.kwargs["timeout"], 40)

    def test_momento_invalido(self, spring, _):
        response = self.client.post("/api/web/cliente/nutricion/sugerencias/",
                                    json.dumps({"momento": "MEDIANOCHE"}), content_type="application/json")
        self.assertEqual(response.status_code, 400)
        spring.assert_not_called()
