"""Proxy de las operaciones de nutrición; Spring conserva y calcula los datos."""
from datetime import date
from urllib.error import HTTPError, URLError

from django.views.decorators.http import require_GET, require_http_methods

from cuentas.api import (
    _headers_cliente,
    _respuesta_spring_json,
    _validar_cliente_activo,
    error,
    objeto_json,
    spring_error,
)
from cuentas.views import _spring_request


def _reenviar_a_spring(request, ruta, metodo, mensaje_error, datos=None, status_exito=200, timeout=5):
    """Valida la sesión activa y reenvía la operación a Spring."""
    id_usuario, respuesta_error = _validar_cliente_activo(request)
    if respuesta_error:
        return respuesta_error

    try:
        resultado = _spring_request(
            ruta,
            payload=datos,
            headers=_headers_cliente(id_usuario),
            method=metodo,
            timeout=timeout,
        )
    except HTTPError as excepcion:
        return spring_error(excepcion)
    except (URLError, TimeoutError, ValueError):
        return error(mensaje_error, 503)

    return _respuesta_spring_json(resultado, status=status_exito)


@require_GET
def alimentos(request):
    """Entrega el catálogo que el cliente puede usar para registrar consumos."""
    return _reenviar_a_spring(
        request,
        '/api/cliente/nutricion/alimentos',
        'GET',
        'No se pudo consultar el catálogo de alimentos.',
    )


@require_GET
def diario(request):
    """Consulta el resumen y los consumos de un día, usando fecha local de Lima por defecto."""
    fecha = request.GET.get('fecha')
    ruta = '/api/cliente/nutricion'
    if fecha:
        try:
            fecha = date.fromisoformat(fecha)
        except ValueError:
            return error('La fecha debe tener formato YYYY-MM-DD.')
        ruta = f'{ruta}?fecha={fecha.isoformat()}'

    return _reenviar_a_spring(
        request,
        ruta,
        'GET',
        'No se pudo consultar el resumen nutricional.',
    )


@require_http_methods(['POST'])
def ingestas(request):
    """Registra un alimento y una cantidad; el cliente sale de la sesión, no del JSON."""
    datos = objeto_json(request)
    if datos is None:
        return error('Envía un objeto JSON con el alimento y la cantidad consumida.')
    return _reenviar_a_spring(
        request,
        '/api/cliente/nutricion/ingestas',
        'POST',
        'No se pudo registrar el consumo.',
        datos,
        status_exito=201,
    )


@require_http_methods(['PUT', 'DELETE'])
def ingesta(request, id_ingesta):
    """Edita o borra un consumo propio; Spring verifica su pertenencia al cliente."""
    datos = None
    if request.method == 'PUT':
        datos = objeto_json(request)
        if datos is None:
            return error('Envía un objeto JSON con el alimento y la cantidad consumida.')

    return _reenviar_a_spring(
        request,
        f'/api/cliente/nutricion/ingestas/{id_ingesta}',
        request.method,
        'No se pudo actualizar o eliminar el consumo.',
        datos,
        status_exito=204 if request.method == 'DELETE' else 200,
    )


@require_http_methods(['GET', 'POST'])
def exclusiones(request):
    """Lista o agrega alergias y preferencias alimentarias del cliente."""
    datos = None
    if request.method == 'POST':
        datos = objeto_json(request)
        nombre = datos.get('nombre') if datos else None
        tipo = datos.get('tipo') if datos else None
        if not isinstance(nombre, str) or not 2 <= len(nombre.strip()) <= 80:
            return error('Escribe el alimento o ingrediente (2 a 80 caracteres).', campos={'nombre': 'Entre 2 y 80 caracteres.'})
        if tipo not in ('ALERGIA', 'PREFERENCIA'):
            return error('Indica si es alergia o preferencia.', campos={'tipo': 'Elige alergia o preferencia.'})
        datos = {'nombre': nombre.strip(), 'tipo': tipo}
    return _reenviar_a_spring(
        request,
        '/api/cliente/nutricion/exclusiones',
        request.method,
        'No se pudo actualizar tu lista de exclusiones.',
        datos,
        status_exito=201 if request.method == 'POST' else 200,
    )


@require_http_methods(['DELETE'])
def exclusion(request, id_exclusion):
    """Quita un alimento de la lista del cliente; Spring verifica que le pertenezca."""
    return _reenviar_a_spring(
        request,
        f'/api/cliente/nutricion/exclusiones/{id_exclusion}',
        'DELETE',
        'No se pudo quitar el alimento de tu lista.',
        status_exito=204,
    )


@require_http_methods(['POST'])
def sugerencias(request):
    """Pide ideas de comida que respeten las exclusiones; la IA puede tardar unos segundos."""
    datos = objeto_json(request) or {}
    momento = datos.get('momento')
    if momento not in (None, 'DESAYUNO', 'ALMUERZO', 'CENA', 'SNACK'):
        return error('Elige desayuno, almuerzo, cena o snack.')
    return _reenviar_a_spring(
        request,
        '/api/cliente/nutricion/sugerencias',
        'POST',
        'No se pudieron preparar las sugerencias.',
        {'momento': momento},
        timeout=40,
    )
