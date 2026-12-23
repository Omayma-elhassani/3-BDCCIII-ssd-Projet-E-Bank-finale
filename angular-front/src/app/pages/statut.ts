import { Component, computed, input } from '@angular/core';
import { LIBELLES, Statut } from '../api';

@Component({
  selector: 'app-statut',
  template: `<span class="statut" [class]="classe()">{{ libelle() }}</span>`,
})
export class StatutBadge {
  readonly valeur = input.required<Statut>();
  protected readonly libelle = computed(() => LIBELLES[this.valeur()]);
  protected readonly classe = computed(() => 'statut ' + this.valeur().toLowerCase());
}
