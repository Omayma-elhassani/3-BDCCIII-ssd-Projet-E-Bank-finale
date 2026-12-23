import { HttpClient, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { Auth } from './auth';

const API = 'http://localhost:9999/api';

export type Statut = 'EN_ATTENTE' | 'ACCEPTEE' | 'REFUSEE';
export interface Demande {
  reference: string; clientId: string; montant: number; dureeMois: number; canal: 'ANGULAR' | 'TELEGRAM';
  statut: Statut; dateDepot: string; dateDecision: string | null; motif: string | null;
}
export interface Compte { numero: string; clientId: string; type: 'COURANT' | 'EPARGNE'; solde: number }
export interface Client { id: string; nom: string; email: string; ville: string }
export interface Notification { id: number; reference: string; message: string; dateCreation: string }
export interface Tableau { enAttente: number; acceptees: number; refusees: number; delaiMoyenMinutes: number | null }
export interface EntreeAudit {
  eventId: string; type: 'DEPOT' | 'DECISION'; canal: string; montant: number; dureeMois: number;
  statut: Statut; motif: string | null; date: string;
}

export const LIBELLES: Record<Statut, string> = {
  EN_ATTENTE: 'En attente', ACCEPTEE: 'Acceptée', REFUSEE: 'Refusée',
};

/** Le jeton n'est envoyé qu'à notre gateway. */
export const ajouterJeton: HttpInterceptorFn = (requete, suite) => {
  if (!requete.url.startsWith(API + '/')) return suite(requete);
  return from(inject(Auth).jeton()).pipe(
    switchMap((jeton) => suite(requete.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } }))),
  );
};

export function messageErreur(e: unknown): string {
  if (!(e instanceof HttpErrorResponse)) return 'Une erreur est survenue.';
  if (e.status === 0) return 'Le serveur ne répond pas. Vérifiez que la gateway est démarrée.';
  if (e.status === 503) return 'Ce service est momentanément indisponible. Réessayez dans un instant.';
  if (e.status === 403) return "Vous n'avez pas le droit d'effectuer cette action.";
  return e.error?.detail ?? 'Une erreur est survenue.';
}

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  mesComptes() { return this.http.get<Compte[]>(`${API}/comptes/mes-comptes`); }
  clients() { return this.http.get<Client[]>(`${API}/clients`); }

  deposer(montant: number, dureeMois: number) {
    return this.http.post<Demande>(`${API}/credits`, { montant, dureeMois });
  }
  mesDemandes() { return this.http.get<Demande[]>(`${API}/credits/mes-demandes`); }
  demandes(statut: Statut | '') {
    return this.http.get<Demande[]>(`${API}/credits`, { params: statut ? { statut } : {} });
  }
  decider(reference: string, acceptee: boolean, motif: string) {
    return this.http.post<Demande>(`${API}/credits/${encodeURIComponent(reference)}/decision`, { acceptee, motif });
  }
  tableau(du: string, au: string) {
    return this.http.get<Tableau>(`${API}/credits/tableau-de-bord`, {
      params: { ...(du && { du }), ...(au && { au }) },
    });
  }

  notifications() { return this.http.get<Notification[]>(`${API}/notifications`); }
  audit(reference: string) {
    return this.http.get<EntreeAudit[]>(`${API}/audit/${encodeURIComponent(reference)}`);
  }

  lienTelegram() { return this.http.get<{ lie: boolean }>(`${API}/telegram/lien`); }
  codeTelegram() { return this.http.post<{ code: string; expiration: string }>(`${API}/telegram/code`, {}); }
}
