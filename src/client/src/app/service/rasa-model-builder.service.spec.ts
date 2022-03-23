import { TestBed } from '@angular/core/testing';

import { RasaModelBuilderService } from './rasa-model-builder.service';

describe('RasaModelBuilderService', () => {
  let service: RasaModelBuilderService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RasaModelBuilderService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
