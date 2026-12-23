import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

bootstrapApplication(App, appConfig).catch(() => {
  document.body.innerHTML =
    '<p style="font:16px sans-serif;margin:3rem">Connexion impossible. Vérifiez que Keycloak est démarré sur le port 8180, puis rechargez la page.</p>';
});
