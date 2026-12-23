import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly keycloak = new Keycloak({
    url: 'http://localhost:8180',
    realm: 'ebank',
    clientId: 'ebank-angular',
  });

  /** Redirige vers la page de connexion Keycloak si nécessaire. */
  async demarrer(): Promise<void> {
    await this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
  }

  get nom(): string {
    return this.keycloak.tokenParsed?.['name'] ?? this.keycloak.tokenParsed?.['preferred_username'] ?? '';
  }

  /** Sert à l'affichage. Les droits réels sont contrôlés par chaque microservice. */
  aRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  async jeton(): Promise<string> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token ?? '';
  }

  deconnecter(): void {
    void this.keycloak.logout({ redirectUri: window.location.origin + '/' });
  }
}
