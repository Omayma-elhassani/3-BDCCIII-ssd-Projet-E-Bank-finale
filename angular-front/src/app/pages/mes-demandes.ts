import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Api, Demande, messageErreur } from '../api';
import { StatutBadge } from './statut';

@Component({
  imports: [DatePipe, DecimalPipe, StatutBadge],
  template: `
    <h1>Mes demandes</h1>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    @if (demandes(); as liste) {
      @if (liste.length) {
        <div class="tableau"><table>
          <thead><tr><th>Référence</th><th>Dépôt</th><th>Canal</th><th class="n">Montant</th><th class="n">Durée</th><th>Statut</th><th>Motif</th></tr></thead>
          <tbody>
            @for (d of liste; track d.reference) {
              <tr>
                <td>{{ d.reference }}</td><td>{{ d.dateDepot | date: 'dd/MM/yyyy HH:mm' }}</td>
                <td>{{ d.canal === 'TELEGRAM' ? 'Telegram' : 'Angular' }}</td>
                <td class="n">{{ d.montant | number }} MAD</td><td class="n">{{ d.dureeMois }} mois</td>
                <td><app-statut [valeur]="d.statut" /></td><td>{{ d.motif }}</td>
              </tr>
            }
          </tbody>
        </table></div>
      } @else { <p>Vous n'avez pas encore déposé de demande.</p> }
    }
  `,
})
export class MesDemandes {
  protected readonly demandes = signal<Demande[] | null>(null);
  protected readonly erreur = signal('');

  constructor() {
    inject(Api).mesDemandes().subscribe({
      next: (d) => this.demandes.set(d),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
