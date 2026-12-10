# Security Policy

## Supported Versions

| Version | Supported |
| :--- | :--- |
| 2.5.x | Yes |
| < 2.5.0 | No |

## Reporting a Vulnerability

If you discover a security vulnerability in **WaveMuzix**, please do **not** open a public GitHub issue. Instead, report it privately to the maintainers:

- **Email**: `wavemuzix@gmail.com` or `hritvikkrishnansajeev@gmail.com`
- **What to include**: A clear description of the vulnerability, reproduction steps, affected files/versions, and any suggested fix.

We will acknowledge receipt within 48 hours and work with you to verify and release a fix responsibly.

## Security Architecture Notes
- Authentication tokens and cookies (YouTube, Spotify, Last.fm, Discord) are stored locally using Android Keystore-backed `EncryptedSharedPreferences`.
- Cleartext HTTP traffic is disabled via `network_security_config.xml`.
- All API keys, SMTP credentials, and release signing passwords must be supplied via `local.properties` or CI environment variables and are never committed to source control.
