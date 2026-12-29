/*
 * Copyright (c) 2002-2022, Mairie de Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.extend.modules.feedback.service;

import fr.paris.lutece.portal.service.util.RepeatedErrorLog;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.api.user.User;
import fr.paris.lutece.plugins.extend.business.extender.ResourceExtenderDTO;
import fr.paris.lutece.plugins.extend.business.extender.history.ResourceExtenderHistory;
import fr.paris.lutece.plugins.extend.modules.feedback.business.ExtendFeedback;
import fr.paris.lutece.plugins.extend.modules.feedback.business.IExtendFeedbackDAO;
import fr.paris.lutece.plugins.extend.modules.feedback.business.config.FeedbackExtenderConfig;
import fr.paris.lutece.plugins.extend.modules.feedback.service.extender.FeedbackResourceExtender;
import fr.paris.lutece.plugins.extend.modules.feedback.util.constants.FeedbackConstants;
import fr.paris.lutece.plugins.extend.service.IExtendableResourceManager;
import fr.paris.lutece.plugins.extend.service.extender.IResourceExtenderService;
import fr.paris.lutece.plugins.extend.service.extender.ResourceExtenderService;
import fr.paris.lutece.plugins.extend.service.extender.config.IResourceExtenderConfigService;
import fr.paris.lutece.plugins.extend.service.extender.history.IResourceExtenderHistoryService;
import fr.paris.lutece.plugins.extend.service.extender.history.ResourceExtenderHistoryService;
import fr.paris.lutece.plugins.workflowcore.exception.ResourceWorkflowLockedException;
import fr.paris.lutece.portal.business.mailinglist.Recipient;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.mail.MailService;
import fr.paris.lutece.portal.service.mailinglist.AdminMailingListService;
import fr.paris.lutece.portal.business.page.Page;
import fr.paris.lutece.portal.service.resource.IExtendableResource;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.LuteceUserService;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.service.template.AppTemplateService;
import fr.paris.lutece.portal.service.util.AppException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import fr.paris.lutece.portal.service.workflow.WorkflowService;
import fr.paris.lutece.util.html.HtmlTemplate;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.enterprise.context.ApplicationScoped;
/**
 * 
 * ExtendFeedbackService
 *
 */
@ApplicationScoped
@Named( "extend-feedback.extendFeedbackService" )
public class ExtendFeedbackService implements IExtendFeedbackService
{
    private static final Logger LOGGER = LogManager.getLogger( );
    private static final RepeatedErrorLog USER_ERRORS = new RepeatedErrorLog( LOGGER );
    
    // TEMPLATE
    private static final String TEMPLATE_FEEDBACK_NOTIFY_MESSAGE = "skin/plugins/extend/modules/feedback/feedback_notify_message.html";
  
    @Inject
    IExtendFeedbackDAO _extendFeedbackDAO;
    @Inject
   	@Named( "extend.resourceExtenderHistoryService" )
    IResourceExtenderHistoryService _resourceHistoryService;
    @Inject
    @Named( "extend-feedback.feedbackResourceExtenderConfigService" )
    IResourceExtenderConfigService _configService;
    @Inject
    @Named( "extend.resourceExtenderService" )
    IResourceExtenderService _resourceExtenderService;
    @Inject
    private WorkflowService _workflowService;
    @Inject
    private IExtendableResourceManager _resourceManager;

    
    /**
     * {@inheritDoc}
     */
	@Override
	public void create( ExtendFeedback extendFeedback )
	{
		_extendFeedbackDAO.insert( extendFeedback, FeedbackPlugin.getPlugin( ) );		
	}

    /**
     * {@inheritDoc}
     */
	@Override
	public void update( ExtendFeedback extendFeedback )
	{
		_extendFeedbackDAO.store( extendFeedback, FeedbackPlugin.getPlugin( ) );		
	}

    /**
     * {@inheritDoc}
     */
	@Override
	public void delete( int nId )
	{
		_extendFeedbackDAO.delete( nId, FeedbackPlugin.getPlugin( ) );		
	}

    /**
     * {@inheritDoc}
     */
	@Override
	public List<ExtendFeedback> findAll( )
	{
		return _extendFeedbackDAO.selectExtendFeedbacksList( FeedbackPlugin.getPlugin( ) );
	}

    /**
     * {@inheritDoc}
     */
	@Override
	public Optional<ExtendFeedback> findById( int nId )
	{
		return _extendFeedbackDAO.load( nId, FeedbackPlugin.getPlugin( ) );
	}

    /**
     * {@inheritDoc}
     */
	@Override
	public List<ExtendFeedback> findAllByIdAndTypeResource( int nIdResource, String strResourceType )
	{
		return _extendFeedbackDAO.findAllByIdAndTypeResource(nIdResource, strResourceType, FeedbackPlugin.getPlugin( ) );
	}
	
    /**
     * {@inheritDoc}
     */
	@Override
	public Optional<ExtendFeedback> findByIdHistory( int nIdHistory )
	{
		return _extendFeedbackDAO.findByIdHistory( nIdHistory, FeedbackPlugin.getPlugin( ) );
	}
	
    /**
     * {@inheritDoc}
     */
	@Override
	public boolean doSubmitFeedback( HttpServletRequest request )
	{
        String strMessage = request.getParameter( FeedbackConstants.PARAMETER_MESSAGE );
        String strIdExtendableResource = request.getParameter( FeedbackConstants.PARAMETER_ID_EXTENDABLE_RESOURCE );
        String strExtendableResourceType = request.getParameter( FeedbackConstants.PARAMETER_EXTENDABLE_RESOURCE_TYPE );
        String strFeedbackType = request.getParameter( FeedbackConstants.PARAMETER_FEEDBACK_TYPE );

        if ( StringUtils.isNotBlank( strMessage ) && StringUtils.isNumeric( strIdExtendableResource ) && StringUtils.isNotBlank( strExtendableResourceType ) )
        {
            FeedbackExtenderConfig config = _configService.find( FeedbackResourceExtender.RESOURCE_EXTENDER, strIdExtendableResource, strExtendableResourceType );
            
            for ( Recipient recipient : AdminMailingListService.getRecipients( config.getIdMailingList(  ) ) )
            {
                if ( StringUtils.isNotBlank( recipient.getEmail( ) ) )
                {
                    doSendMail( request, strMessage, strIdExtendableResource, strExtendableResourceType, recipient );
                }
            }

            LuteceUser user = SecurityService.isAuthenticationEnable( ) ? SecurityService.getInstance( ).getRegisteredUser( request ) : null;
            ResourceExtenderHistory resourceExtenderHistory = new ResourceExtenderHistory( );
            resourceExtenderHistory.setExtenderType( FeedbackResourceExtender.RESOURCE_EXTENDER );
            resourceExtenderHistory.setIdExtendableResource( strIdExtendableResource );
            resourceExtenderHistory.setExtendableResourceType( strExtendableResourceType );
            resourceExtenderHistory.setIpAddress( request.getRemoteAddr( ) );
            resourceExtenderHistory.setUserGuid( user != null ? user.getName( ) : StringUtils.EMPTY );
            _resourceHistoryService.create( resourceExtenderHistory );
            
            ExtendFeedback extendFeedback = new ExtendFeedback(  );
            extendFeedback.setIdResource( Integer.parseInt( strIdExtendableResource ) );
            extendFeedback.setResourceType( strExtendableResourceType );
            extendFeedback.setComment( strMessage );
            extendFeedback.setResourceExtenderHistory( resourceExtenderHistory );
            extendFeedback.setFeedbackType( strFeedbackType );
            extendFeedback.setLuteceUserName( user != null ? user.getName( ) : StringUtils.EMPTY );
            extendFeedback.setEmail( user != null ? user.getEmail( ) : StringUtils.EMPTY  );
            
            create( extendFeedback );
            
            // Process workflow
            doProcessWorkflow( extendFeedback, config );
            
            return true;
        }
        return false;
	}

	/**
	 * Send mail
	 * @param request
	 * @param strMessage
	 * @param strIdExtendableResource
	 * @param strExtendableResourceType
	 * @param recipient
	 */
	private void doSendMail(HttpServletRequest request, String strMessage, String strIdExtendableResource,
			String strExtendableResourceType, Recipient recipient)
	{
		Map<String, Object> model = new HashMap< >(  );

		String strSenderEmail = MailService.getNoReplyEmail( );
		String strResourceName = _resourceExtenderService.getExtendableResourceName( strIdExtendableResource, strExtendableResourceType );

		Object[] params = { strResourceName };
		String strSubject = I18nService.getLocalizedString( FeedbackConstants.MESSAGE_NOTIFY_SUBJECT, params, request.getLocale(  ) );

		model.put( FeedbackConstants.MARK_RESOURCE_EXTENDER_NAME, strResourceName );
		model.put( FeedbackConstants.MARK_MESSAGE, strMessage );

		HtmlTemplate template = AppTemplateService.getTemplate( TEMPLATE_FEEDBACK_NOTIFY_MESSAGE, request.getLocale(  ), model );

		MailService.sendMailHtml( recipient.getEmail(  ), recipient.getEmail(  ), strSenderEmail, strSubject, template.getHtml(  ) );
	}

	@Override
	public boolean isFeedbackOpen( String strIdExtendableResource, String strExtendableResourceType, HttpServletRequest request )
	{
		if ( !StringUtils.isNumeric( strIdExtendableResource ) || StringUtils.isBlank( strExtendableResourceType )
				|| StringUtils.containsAny( strExtendableResourceType, "%*" ) )
		{
			return false;
		}

		ResourceExtenderDTO extender = _resourceExtenderService.findResourceExtenderIncludingWildcard( FeedbackResourceExtender.RESOURCE_EXTENDER,
				strIdExtendableResource, strExtendableResourceType );

		if ( ( extender == null ) || !extender.isIsActive( ) )
		{
			return false;
		}

		return isExistingResource( _resourceManager, strIdExtendableResource, strExtendableResourceType, request );
	}

	/**
	 * Tells whether a resource exists, when a service of its type can look it up (types without such a service are accepted).
	 *
	 * @param resourceManager the manager of the extendable resources
	 * @param strIdExtendableResource the id of the resource
	 * @param strExtendableResourceType the type of the resource
	 * @param request the request
	 * @return true if the resource can receive a feedback
	 */
	static boolean isExistingResource( IExtendableResourceManager resourceManager, String strIdExtendableResource, String strExtendableResourceType,
			HttpServletRequest request )
	{
		if ( resourceManager.getExtendableResourceService( strExtendableResourceType ) == null )
		{
			return true;
		}

		// the page service of the core returns an empty page (id 0) for an unknown id
		IExtendableResource resource = resourceManager.getResource( strIdExtendableResource, strExtendableResourceType );

		if ( ( resource == null ) || !strIdExtendableResource.equals( resource.getIdExtendableResource( ) ) )
		{
			return false;
		}

		// a page restricted to a role the visitor does not hold: same rule as the portal
		return !( resource instanceof Page ) || ( (Page) resource ).isVisible( request );
	}

	@Override
	public List<ExtendFeedback> findAllExtendFeedback(HttpServletRequest request , ResourceExtenderDTO resourceExtenderDTO)
	{
        String strStatus = request.getParameter( FeedbackConstants.PARAMETER_FILTER_STATUS );
        String strSorting = request.getParameter( FeedbackConstants.PARAMETER_FILTER_SORTING );
        String strExtendableResourceTypeFilter = request.getParameter( FeedbackConstants.PARAMETER_FILTER_RESOURCE_TYPE );
        String strFeedbackTypeFilter = request.getParameter( FeedbackConstants.PARAMETER_FEEDBACK_TYPE_FILTER );
        
		return _extendFeedbackDAO.selectExtendFeedbacksList( strStatus, strSorting, strFeedbackTypeFilter, strExtendableResourceTypeFilter, resourceExtenderDTO, FeedbackPlugin.getPlugin( ) );
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean doProcessWorkflow( ExtendFeedback extendFeedback, FeedbackExtenderConfig config )
	{	
        if ( config.getIdWorkflow( ) > 0 )
        {
        	User user = null;
        	String strGuid = extendFeedback.getResourceExtenderHistory( ) == null ? null : extendFeedback.getResourceExtenderHistory( ).getUserGuid( );
        	// a visitor who is not signed in has no guid
        	if ( StringUtils.isNotBlank( strGuid ) && SecurityService.isAuthenticationEnable( ) )
        	{
        		user = LuteceUserService.getLuteceUserFromName( strGuid );
        		if ( user == null )
        		{
        			USER_ERRORS.warnWithoutException( "user", "The author of the feedback " + extendFeedback.getId( ) + " is not found, the workflow goes on without a user" );
        		}
        	}
            _workflowService.getState( extendFeedback.getId( ), extendFeedback.getResourceType( ), config.getIdWorkflow( ), extendFeedback.getIdResource( ) );
            try
            {
                _workflowService.executeActionAutomatic( extendFeedback.getId( ), extendFeedback.getResourceType( ), config.getIdWorkflow( ), extendFeedback.getIdResource( ), user );
            }
            catch( AppException e )
            {
                if ( !( e.getCause( ) instanceof ResourceWorkflowLockedException ) )
                {
                    throw e;
                }

                // The automatic action daemon is already processing this feedback: the creation of the feedback must not fail
                LOGGER.info( "Automatic action skipped for the feedback {}: {}", extendFeedback.getId( ), e.getCause( ).getMessage( ) );
            }
            
            return true;
        }
		return false;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean isAuthorized( HttpServletRequest request, FeedbackExtenderConfig config )
	{
		return ( config.isAuthenticatedMode( ) && SecurityService.getInstance( ).getRegisteredUser( request ) != null ) 
				||  !config.isAuthenticatedMode( );
	}

}
