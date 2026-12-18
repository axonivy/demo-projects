package ch.ivyteam.ivy.wfdemo.workflowsystemevent;

import java.util.EnumSet;
import java.util.List;

import ch.ivyteam.ivy.event.ISystemEventListener;
import ch.ivyteam.ivy.event.SystemEvent;
import ch.ivyteam.ivy.event.SystemEventCategory;
import ch.ivyteam.ivy.process.eventstart.AbstractProcessStartEventBean;
import ch.ivyteam.ivy.process.eventstart.IProcessStartEventBeanRuntime;
import ch.ivyteam.ivy.process.extension.ProgramConfig;
import ch.ivyteam.ivy.process.program.ui.ProgramEditorUi;
import ch.ivyteam.ivy.process.program.ui.ProgramUiBuilder;
import ch.ivyteam.ivy.process.program.ui.select.SelectItem;
import ch.ivyteam.ivy.request.RequestException;
import ch.ivyteam.ivy.service.ServiceException;
import ch.ivyteam.ivy.workflow.WorkflowSystemEvent;

public class WorkflowSystemEventListenerBean extends AbstractProcessStartEventBean implements ProgramEditorUi {

  private static final String WORKFLOW_SYSTEM_EVENT_KEY = "workflowSystemEventKey";

  private ISystemEventListener listener;

  public WorkflowSystemEventListenerBean() {
    super(WorkflowSystemEventListenerBean.class.getSimpleName(),
        "Starts a process when a workflow system event is detected");
  }

  @Override
  public void initialize(IProcessStartEventBeanRuntime eventRuntime, ProgramConfig programConfig) {
    super.initialize(eventRuntime, programConfig);
    String event = programConfig.get(WORKFLOW_SYSTEM_EVENT_KEY);
    System.out.println("Initializing WorkflowSystemEventListener with event: " + event);
    this.listener = new WorkflowSystemEventListener(event);
    eventRuntime.poll().disable();
  }

  @Override
  public void start() throws ServiceException {
    super.start();
    getEventBeanRuntime().getProcessModelVersion().app().systemEventDispatcher()
        .addSystemEventListener(EnumSet.of(SystemEventCategory.WORKFLOW), this.listener);
  }

  @Override
  public void stop() throws ServiceException {
    getEventBeanRuntime().getProcessModelVersion().app().systemEventDispatcher()
        .removeSystemEventListener(EnumSet.of(SystemEventCategory.WORKFLOW), this.listener);
    super.stop();
  }

  private class WorkflowSystemEventListener implements ISystemEventListener {

    private final String workflowSystemEvent;

    public WorkflowSystemEventListener(String workflowSystemEvent) {
      this.workflowSystemEvent = workflowSystemEvent;
    }

    @Override
    public void handleSystemEvent(SystemEvent<?> event) {
      if (!event.getName().equals(workflowSystemEvent)) {
        return;
      }
      try {
        getEventBeanRuntime().processStarter()
            .withReason("System event '" + workflowSystemEvent + "' detected")
            .withParameter("eventParameters", event.getParameter())
            .start();
      } catch (RequestException ex) {
        throw new RuntimeException(ex);
      }
    }
  }

  @Override
  public void editor(ProgramUiBuilder ui) {
    ui.select(WORKFLOW_SYSTEM_EVENT_KEY)
        .items(List.of(
            SelectItem.of(WorkflowSystemEvent.TASK_CREATED, "Task Created", "✅️", ""),
            SelectItem.of(WorkflowSystemEvent.TASK_CHANGED, "Task Changed", "✅️", ""),
            SelectItem.of(WorkflowSystemEvent.CASE_CREATED, "Case Created", "📋️", ""),
            SelectItem.of(WorkflowSystemEvent.CASE_CHANGED, "Case Changed", "📋️", "")))
        .label("System event to listen for")
        .create();
  }
}
