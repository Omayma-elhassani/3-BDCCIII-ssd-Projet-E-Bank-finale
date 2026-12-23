import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api, Demande, Statut, messageErreur } from '../api';
import { StatutBadge } from './statut';

@Component({
  imports: [DatePipe, DecimalPipe, FormsModule, RouterLink, StatutBadge],
  template: `
    <h1>Demandes de crédit</h1>
    <div class="filtre">
      <div><label for="statut">Statut</label>
        <select id="statut" [(ngModel)]="statut" (ngModelChange)="charger()">
          <option value="EN_ATTENTE">En attente</option><option value="ACCEPTEE">Acceptées</option>
          <option value="REFUSEE">Refusées</option><option value="">Toutes</option>
        </select></div>
    </div>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    @if (choisie(); as d) {
      <section class="carte etroit">
        <h2>Traiter {{ d.reference }}</h2>
        <p>{{ noms()[d.clientId] ?? 'Client' }}, {{ d.montant | number }} MAD sur {{ d.dureeMois }} mois</p>
        <label for="motif">Motif (obligatoire)</label>
        <textarea id="motif" rows="3" maxlength="255" [(ngModel)]="motif"></textarea>
        <div class="actions">
          <button type="button" [disabled]="!motif.trim() || envoi()" (click)="decider(d, true)">Accepter</button>
          <button type="button" class="danger" [disabled]="!motif.trim() || envoi()" (click)="decider(d, false)">Refuser</button>
          <button type="button" class="secondaire" (click)="choisie.set(null)">Fermer</button>
        </div>
      </section>
    }
    @if (demandes(); as liste) {
      @if (liste.length) {
        <div class="tableau"><table>
          <thead><tr><th>Référence</th><th>Client</th><th>Dépôt</th><th>Canal</th><th class="n">Montant</th><th class="n">Durée</th><th>Statut</th><th>Suite</th></tr></thead>
          <tbody>
            @for (d of liste; track d.reference) {
              <tr>
                <td><a routerLink="/conseiller/audit" [queryParams]="{ reference: d.reference }">{{ d.reference }}</a></td>
                <td>{{ noms()[d.clientId] ?? 'Client' }}</td><td>{{ d.dateDepot | date: 'dd/MM/yyyy HH:mm' }}</td>
                <td>{{ d.canal === 'TELEGRAM' ? 'Telegram' : 'Angular' }}</td>
                <td class="n">{{ d.montant | number }} MAD</td><td class="n">{{ d.dureeMois }} mois</td>
                <td><app-statut [valeur]="d.statut" /></td>
                <td>@if (d.statut === 'EN_ATTENTE') {
                  <button type="button" class="secondaire" (click)="choisir(d)">Traiter</button>
                } @else { {{ d.motif }} }</td>
              </tr>
            }
          </tbody>
        </table></div>
      } @else { <p>Aucune demande pour ce filtre.</p> }
    }
  `,
})
export class Traitement {
  private readonly api = inject(Api);
  protected statut: Statut | '' = 'EN_ATTENTE';
  protected motif = '';
  protected readonly demandes = signal<Demande[] | null>(null);
  protected readonly choisie = signal<Demande | null>(null);
  protected readonly noms = signal<Record<string, string | undefined>>({});
  protected readonly envoi = signal(false);
  protected readonly erreur = signal('');

  constructor() {
    this.charger();
    // Sans customer-service, la liste reste utilisable : seul le nom manque.
    this.api.clients().subscribe({
      next: (c) => this.noms.set(Object.fromEntries(c.map((x) => [x.id, x.nom]))),
      error: () => {},
    });
  }

  charger(): void {
    this.erreur.set('');
    this.api.demandes(this.statut).subscribe({
      next: (d) => this.demandes.set(d),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  choisir(demande: Demande): void {
    this.motif = '';
    this.choisie.set(demande);
  }

  decider(demande: Demande, acceptee: boolean): void {
    this.envoi.set(true);
    this.erreur.set('');
    this.api.decider(demande.reference, acceptee, this.motif.trim()).subscribe({
      next: () => { this.envoi.set(false); this.choisie.set(null); this.charger(); },
      error: (e) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); },
    });
  }
}
