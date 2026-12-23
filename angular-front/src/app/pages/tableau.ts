import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api, Tableau, messageErreur } from '../api';

@Component({
  imports: [FormsModule],
  template: `
    <h1>Tableau de bord</h1>
    <form class="filtre" (ngSubmit)="charger()">
      <div><label for="du">Déposées du</label><input id="du" type="date" name="du" [(ngModel)]="du" [max]="au" /></div>
      <div><label for="au">au</label><input id="au" type="date" name="au" [(ngModel)]="au" [min]="du" /></div>
      <button type="submit">Filtrer</button>
      <button type="button" class="secondaire" (click)="du = ''; au = ''; charger()">Tout afficher</button>
    </form>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    @if (tableau(); as t) {
      <div class="grille" aria-live="polite">
        <section class="carte"><h2>En attente</h2><p class="montant">{{ t.enAttente }}</p></section>
        <section class="carte"><h2>Acceptées</h2><p class="montant">{{ t.acceptees }}</p></section>
        <section class="carte"><h2>Refusées</h2><p class="montant">{{ t.refusees }}</p></section>
        <section class="carte"><h2>Délai moyen de décision</h2><p class="montant">{{ delai(t.delaiMoyenMinutes) }}</p></section>
      </div>
    }
  `,
})
export class TableauDeBord {
  private readonly api = inject(Api);
  protected du = '';
  protected au = '';
  protected readonly tableau = signal<Tableau | null>(null);
  protected readonly erreur = signal('');

  constructor() {
    this.charger();
  }

  charger(): void {
    this.erreur.set('');
    this.api.tableau(this.du, this.au).subscribe({
      next: (t) => this.tableau.set(t),
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  protected delai(minutes: number | null): string {
    if (minutes === null) return 'Aucune décision';
    if (minutes < 1) return "Moins d'1 min";
    const total = Math.round(minutes);
    if (total < 60) return `${total} min`;
    if (total < 1440) return `${Math.floor(total / 60)} h ${total % 60} min`;
    return `${Math.floor(total / 1440)} j ${Math.floor((total % 1440) / 60)} h`;
  }
}
