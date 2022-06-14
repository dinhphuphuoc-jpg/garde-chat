import { TestBed } from '@angular/core/testing';

import { ChatbotHttpApiService } from './chatbot-http-api.service';

describe('ChatbotHttpApiService', () => {
  let service: ChatbotHttpApiService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ChatbotHttpApiService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
