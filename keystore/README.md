# Firma de VaultTube

`vaulttube-signing.tar.gz.enc` contiene la keystore de release
(`vaulttube-release.jks`) y `CREDENCIALES.txt` con sus contraseñas, todo cifrado
con **AES-256-CBC + PBKDF2 (600 000 iteraciones)** mediante OpenSSL.

La contraseña del archivo **no se guarda en el repositorio**: se comparte por un
canal aparte (gestor de contraseñas o mensaje privado). Sin ella el archivo no
sirve de nada, aunque el repo se filtre.

## Descifrar

```powershell
openssl enc -d -aes-256-cbc -pbkdf2 -iter 600000 `
  -in keystore/vaulttube-signing.tar.gz.enc `
  -out keystore/payload.tar.gz
tar -xzf keystore/payload.tar.gz -C keystore
```

En Linux/macOS es el mismo comando. `openssl` viene con Git para Windows
(`C:\Program Files\Git\usr\bin\openssl.exe`).

## Instalar en otra PC

1. Descifra y copia `vaulttube-release.jks` a `~/.vaulttube/` (en Windows,
   `C:\Users\<usuario>\.vaulttube\`).
2. Añade las cuatro propiedades a `~/.gradle/gradle.properties` con los valores
   de `CREDENCIALES.txt`:

   ```properties
   VAULT_STORE_FILE=C:\\Users\\<usuario>\\.vaulttube\\vaulttube-release.jks
   VAULT_STORE_PASSWORD=...
   VAULT_KEY_ALIAS=...
   VAULT_KEY_PASSWORD=...
   ```

3. Compila la release con las tareas de siempre. La firma se activa sola: si
   falta cualquier `VAULT_*` o el archivo, `assembleRelease` sale **sin firmar**
   (decisión D-06).

## Reglas

- **No** subir nunca `*.jks`, `*.keystore`, `key.properties` ni el payload
  descifrado: `.gitignore` ya los excluye, pero no los fuerces con `git add -f`.
- La clave del archivo `.enc` es la única barrera. Si se compromete, hay que
  rotar la keystore (y con ella la identidad de firma de la app).
- Este README puede subirse; las credenciales no.
