# LoginViewModel: descripción de métodos

Para: Santiago
Historia de usuario: HU 1.0 Ventana Login y Registro
Archivo: `app/src/main/java/com/dogapp/viewmodel/LoginViewModel.kt`

## Qué hace

Recibe lo que el usuario escribe en Login, decide cuándo se habilitan los botones, pide a `AuthRepository` que valide con Firebase Auth y publica el resultado para que `LoginFragment` navegue o muestre el Toast.

Se crea con Hilt (`@HiltViewModel` y `@Inject constructor`) y su única dependencia es `AuthRepository`. No conoce Firebase ni clases de Android, así que en las pruebas basta con simular (mock) `AuthRepository`.

## Datos que publica (LiveData)

| LiveData | Valor inicial | Significado |
|---|---|---|
| `isFormComplete: Boolean` | `false` | `true` cuando Email y Password están llenos. Habilita "Login" y "Regístrate". |
| `isLoading: Boolean` | `false` | `true` mientras Firebase responde. Muestra el loading. |
| `authStatus: AuthStatus?` | sin valor | Resultado de la última operación: `SUCCESS`, `LOGIN_ERROR` o `REGISTER_ERROR`. Vuelve a `null` cuando la vista ya lo atendió. |

## Métodos públicos

### `onFieldsChanged(email: String, password: String)`

- **Cuándo se llama:** cada vez que cambia el texto de cualquiera de los dos campos.
- **Qué hace:** pone `isFormComplete` en `true` solo si ninguno de los dos está vacío ni contiene solo espacios.
- **Criterios:** 8, 9, 12 y 13.
- **Casos para probar:** ambos vacíos, solo uno lleno, email con solo espacios (`false`) y ambos llenos (`true`).

### `login(email: String, password: String)`

- **Cuándo se llama:** al tocar el botón "Login".
- **Qué hace:**
  1. Si ya hay una petición en curso, no hace nada.
  2. Pone `isLoading` en `true`.
  3. Llama a `repository.login()` con el email sin espacios al inicio ni al final.
  4. Pone `isLoading` en `false` y publica `SUCCESS` o `LOGIN_ERROR`.
- **Efecto en la vista:** `SUCCESS` navega a Home (HU 2.0). `LOGIN_ERROR` muestra el Toast "Login incorrecto".
- **Criterios:** 10 y 11.
- **Casos para probar:** el repositorio devuelve `Result.success(Unit)`, el repositorio devuelve `Result.failure(...)` y un email con espacios alrededor.

### `register(email: String, password: String)`

- **Cuándo se llama:** al tocar el texto "Regístrate".
- **Qué hace:** los mismos pasos que `login`, pero con `repository.register()`, que crea el usuario en Firebase.
- **Efecto en la vista:** `SUCCESS` navega a Home. `REGISTER_ERROR` muestra el Toast "Error en el registro".
- **Criterios:** 14 y 15.
- **Casos para probar:** registro exitoso y registro con un email que ya existe (el repositorio devuelve `Result.failure(...)`).
- **Importante:** Firebase exige contraseñas de mínimo 6 caracteres. Con menos de 6 dígitos el registro falla y sale "Error en el registro".

### `resetAuthStatus()`

- **Cuándo se llama:** apenas `LoginFragment` recibe un resultado.
- **Qué hace:** pone `authStatus` en `null`, para que el Toast o la navegación no se repitan al rotar la pantalla.
- **Caso para probar:** después de un login fallido, llamarlo deja `authStatus` en `null`.

## Método privado

### `authenticate(errorStatus: AuthStatus, request: suspend () -> Result<Unit>)`

Contiene los pasos comunes de `login` y `register`: evita peticiones dobles, maneja `isLoading` y publica el resultado. Se prueba a través de esos dos métodos.

## Cómo preparar las pruebas

Se usa la misma configuración de `CitaViewModelTest`: `InstantTaskExecutorRule` y `Dispatchers.setMain(UnconfinedTestDispatcher())`.

```kotlin
val repository = mock(AuthRepository::class.java)
val viewModel = LoginViewModel(repository)

`when`(repository.login("ana@correo.com", "123456")).thenReturn(Result.success(Unit))
viewModel.login("ana@correo.com", "123456")

assertEquals(AuthStatus.SUCCESS, viewModel.authStatus.value)
```
