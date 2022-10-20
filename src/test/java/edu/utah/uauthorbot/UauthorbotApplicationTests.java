package edu.utah.uauthorbot;

import edu.utah.uauthorbot.rasamodel.*;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
class UauthorbotApplicationTests {

	private String nluSample = "version: \"3.0\"\n" +
			"nlu:\n" +
			"- intent: greet\n" +
			"  examples: |\n" +
			"    - hey\n" +
			"    - hello\n" +
			"    - hi\n" +
			"    - what's up\n" +
			"- intent: goodbye\n" +
			"  examples: |\n" +
			"    - goodbye\n" +
			"    - ciao\n" +
			"    - see you later\n" +
			"    - bye\n";

	private String domainSample = "version: '3.0'\n" +
			"session_config:\n" +
			"  session_expiration_time: 60\n" +
			"  carry_over_slots_to_new_session: true\n" +
			"intents:\n" +
			"- greet\n" +
			"- second_greet\n" +
			"- continue1\n" +
			"responses:\n" +
			"  utter_greet:\n" +
			"  - text: > \n" +
			"      Hello!\n" +
			"  utter_options:\n" +
			"  - text: > \n" +
			"      What do you want\n" +
			"    buttons:\n" +
			"    - title: Light\n" +
			"      payload: /light\n" +
			"    - title: Darkness\n" +
			"      payload: /darkness";

	private String storiesSample = "version: \"3.0\"\n" +
			"stories:\n" +
			"- story: happy path\n" +
			"  steps:\n" +
			"  - intent: greet\n" +
			"  - action: utter_1\n" +
			"  - action: utter_2\n" +
			"  - intent: second_greet\n" +
			"  metadata:\n" +
			"    group: giabot\n" +
			"- story: branch_haskids\n" +
			"  steps:\n" +
			"  - checkpoint: checkpoint_kidsquestion\n" +
			"  - intent: informsiblings\n" +
			"  - action: utter_28\n" +
			"  - checkpoint: merge_to_mainchat";

//	//Tests in this place are being ignored as the Java code is no longer generating the YML files for RASA, we now do that on the UI level.
//	@Ignore
//	@Test
//	void nluYamlGeneration() {
//		Nlu nlu= new Nlu();
//
//		Intent intent = new Intent();
//		intent.setIntent("greet");
//		intent.getExamples().add("hey");
//		intent.getExamples().add("hello");
//		intent.getExamples().add("hi");
//		intent.getExamples().add("what's up");
//		nlu.getIntents().add(intent);
//
//		intent = new Intent();
//		intent.setIntent("goodbye");
//		intent.getExamples().add("goodbye");
//		intent.getExamples().add("ciao");
//		intent.getExamples().add("see you later");
//		intent.getExamples().add("bye");
//		nlu.getIntents().add(intent);
//
//		assert( nluSample.trim().equals(nlu.toYaml().trim()));
//	}
//
//	@Ignore
//	@Test
//	void domainYamlGeneration() {
//		Domain domain = new Domain();
//		String[] sIntents = {"greet", "second_greet", "continue1"};
//		for (String sIntent: sIntents)
//			domain.getIntents().add(sIntent);
//
//		Response response = new Response();
//		response.setUtter("utter_greet");
//		response.setText("Hello!");
//
//		Response response2 = new Response();
//		response2.setUtter("utter_options");
//		response2.setText("What do you want");
//		ResponseButton button1 = new ResponseButton();
//		button1.setTitle("Light");
//		button1.setPayload("/light");
//		ResponseButton button2 = new ResponseButton();
//		button2.setTitle("Darkness");
//		button2.setPayload("/darkness");
//		response2.getButtons().add(button1);
//		response2.getButtons().add(button2);
//
//		domain.getResponses().add(response);
//		domain.getResponses().add(response2);
//
//		assert(domainSample.trim().equals(domain.toYaml().trim()));
//	}
//
//	@Ignore
//	@Test
//	void storiesYamlGenerationTest() {
//		Stories stories = new Stories();
//		Story story1 = new Story();
//		Story story2 = new Story();
//
//		story1.setStory("happy path");
//		story1.getSteps().add( Step.buildIntent("greet") );
//		story1.getSteps().add( Step.buildAction("utter_1") );
//		story1.getSteps().add( Step.buildAction("utter_2") );
//		story1.getSteps().add( Step.buildIntent("second_greet") );
//		story1.setMetadataGroup("giabot");
//		stories.getStories().add(story1);
//
//		story2.setStory("branch_haskids");
//		story2.setInboundCheckpoint("checkpoint_kidsquestion");
//		story2.getSteps().add( Step.buildIntent("informsiblings"));
//		story2.getSteps().add( Step.buildAction("utter_28"));
//		story2.setOutboundCheckpoint("merge_to_mainchat");
//		stories.getStories().add(story2);
//		assert (storiesSample.trim().equals(stories.toYaml().trim()));
//	}

}
