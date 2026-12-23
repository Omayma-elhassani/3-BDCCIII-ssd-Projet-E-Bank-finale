import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Api, Compte, messageErreur } from '../api';

@Component({
  imports: [DecimalPipe, RouterLink],
  template: `
    <h1>Mes comptes</h1>
    @if (erreur()) { <p class="erreur" role="alert">{{ erreur() }}</p> }
    <div class="grille">
      @for (c of comptes(); track c.numero) {
        <section class="carte">
          <h2>{{ c.type === 'COURANT' ? 'Compte courant' : 'Compte épargne' }}</h2>
          <p class="montant">{{ c.solde | number: '1.2-2' }} MAD</p>
          <p class="note">{{ c.numero }}</p>
        </section>
      } @empty {
        @if (charge()) { <p>Aucun compte n'est rattaché à votre profil.</p> }
      }
    </div>
    <p><a class="bouton" routerLink="/credit">Demander un crédit</a></p>
  `,
})
export class Comptes {
  protected readonly comptes = signal<Compte[]>([]);
  protected readonly charge = signal(false);
  protected readonly erreur = signal('');

  constructor() {
    inject(Api).mesComptes().subscribe({
      next: (c) => { this.comptes.set(c); this.charge.set(true); },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }
}
