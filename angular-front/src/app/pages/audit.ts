import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Api, EntreeAudit, messageErreur } from '../api';
import { StatutBadge } from './statut';

@Component({
  imports: [DatePipe, DecimalPipe, FormsModule, StatutBadge],
  template: `
    <h1>Historique d'une demande</h1>
    <form class="filtre" (ngSubmit)="chercher()">
      <div><label for="ref">Référence</label>
        <input id="ref" name="ref" [(ngModel)]="reference" placeholder="DC-..." required /></div>
      <button type="submit">Rechercher</button>
    </form>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    @if (entrees(); as liste) {
      @for (e of liste; track e.eventId) {
        <article class="carte ligne">
          <h2>{{ e.type === 'DEPOT' ? 'Dépôt' : 'Décision' }} <app-statut [valeur]="e.statut" /></h2>
          <p>{{ e.montant | number }} MAD sur {{ e.dureeMois }} mois, canal {{ e.canal === 'TELEGRAM' ? 'Telegram' : 'Angular' }}</p>
          @if (e.motif) { <p>Motif : {{ e.motif }}</p> }
          <p class="note">{{ e.date | date: 'dd/MM/yyyy HH:mm:ss' }}</p>
        </article>
      } @empty { <p>Aucun événement pour cette référence.</p> }
    }
  `,
})
export class Audit {
  private readonly api = inject(Api);
  protected reference = inject(ActivatedRoute).snapshot.queryParamMap.get('reference') ?? '';
  protected readonly entrees = signal<EntreeAudit[] | null>(null);
  protected readonly erreur = signal('');

  constructor() {
    if (this.reference) this.chercher();
  }

  chercher(): void {
    const reference = this.reference.trim();
    if (!reference) return;
    this.erreur.set('');
    this.api.audit(reference).subscribe({
      next: (e) => this.entrees.set(e),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
